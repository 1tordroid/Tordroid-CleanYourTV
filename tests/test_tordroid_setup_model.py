"""tools/tordroid-setup.* use the Xiaomi list only on the model it was tested on; other models get their own lists named."""
import os
import shutil
import stat
import subprocess
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
# Answers like a TV that has every package. The model comes from FAKE_MODEL.
FAKE = r'''#!/usr/bin/env bash
case "$*" in
  *get-state*) echo device ;;
  *ro.product.model*) echo "$FAKE_MODEL" ;;
  *"pm path"*) echo package:/x.apk ;;
esac
'''
FAKE_CMD = '''@echo off
echo %* | findstr /c:"get-state" >nul && echo device && exit /b
echo %* | findstr /c:"ro.product.model" >nul && echo %FAKE_MODEL%&& exit /b
echo %* | findstr /c:"pm path" >nul && echo package:/x.apk
exit /b 0
'''


class SetupModel(unittest.TestCase):
    def dry_run(self, command, model):
        with tempfile.TemporaryDirectory() as folder:
            sh = Path(folder, "adb")
            sh.write_text(FAKE, encoding="utf-8", newline="\n")
            sh.chmod(sh.stat().st_mode | stat.S_IXUSR)
            Path(folder, "adb.cmd").write_text(FAKE_CMD, encoding="utf-8")
            env = dict(os.environ, FAKE_MODEL=model, PATH=folder + os.pathsep + os.environ["PATH"])
            env.pop("LIST", None)
            out = subprocess.run(command, cwd=ROOT, env=env, capture_output=True, text=True, timeout=120)
            self.assertEqual(0, out.returncode, out.stdout + out.stderr)
            return out.stdout

    def check(self, command):
        tested = self.dry_run(command, "MiTV-MZTU0")
        self.assertIn("pm disable-user", tested)
        named = self.dry_run(command, "MiTV-AXFR2")
        self.assertNotIn("pm disable-user", named)
        self.assertIn("xiaomi-mitv-axfr2", named)
        self.assertIn("set-home-activity", named)
        unknown = self.dry_run(command, "No Such TV 9000")
        self.assertNotIn("pm disable-user", unknown)
        self.assertIn("No list names this model", unknown)

    @unittest.skipIf(os.name == "nt" or not shutil.which("bash"), "the bash script runs on macOS and Linux")
    def test_bash(self):
        self.check(["bash", "tools/tordroid-setup.sh", "--dry-run", "192.0.2.1"])

    @unittest.skipUnless(os.name == "nt", "Windows PowerShell only")
    def test_powershell(self):
        self.check(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File",
                    "tools\\tordroid-setup.ps1", "-TvIp", "192.0.2.1", "-DryRun"])


if __name__ == "__main__":
    unittest.main()
