package com.gathin.tvhome;

/**
 * Tordroid-CleanYourTV: the guided first run as a small state machine, kept apart from Android so the JVM tests can
 * walk it. The step is saved after every move, so leaving in the middle (Home, Back, a refused prompt, a crash)
 * resumes at the same step; an unknown saved value starts again at the welcome screen.
 */
final class FirstRunSteps {
    static final int WELCOME = 0;
    /** Step 1: switch on the Home button helper in Settings > Accessibility. */
    static final int ALLOW_HOME = 1;
    /** Step 1 again, after coming back with the helper still off: Try again or Skip. */
    static final int ALLOW_HOME_RETRY = 2;
    /** Step 2: become the Home app where the TV offers the choice; the family theme is already in place. */
    static final int SET_UP = 3;
    /** Step 3: add your own line? */
    static final int MY_LINE = 4;
    /** Step 4: Start opens Home. */
    static final int START = 5;
    /** Finished; Home no longer opens the guide. */
    static final int DONE = 6;

    /** What the owner chose on a step. */
    static final int NEXT = 0;
    static final int SKIP = 1;
    /** Came back from Settings > Accessibility (or the Home prompt); {@code helperOn} says what was found. */
    static final int RETURNED = 2;

    private FirstRunSteps() {
    }

    /** A saved step read back; anything out of range starts over. */
    static int restore(int saved) {
        return saved >= WELCOME && saved <= DONE ? saved : WELCOME;
    }

    /** The step after {@code step} for {@code choice}. Never throws; an unknown input stays put. */
    static int next(int step, int choice, boolean helperOn) {
        switch (restore(step)) {
            case WELCOME:
                if (choice == SKIP) return DONE;
                return helperOn ? SET_UP : ALLOW_HOME;
            case ALLOW_HOME:
            case ALLOW_HOME_RETRY:
                if (choice == SKIP) return SET_UP;
                if (choice == RETURNED) return helperOn ? SET_UP : ALLOW_HOME_RETRY;
                return step;   // NEXT opens the settings; the move happens when the owner comes back
            case SET_UP:
                return MY_LINE;
            case MY_LINE:
                return START;   // Edit my line or Not now: both go on; the editor is its own screen
            case START:
                return DONE;
            default:
                return DONE;
        }
    }

    /** Whether Home should open the guide on this start. */
    static boolean shouldShow(int saved, boolean skippedForGood) {
        return !skippedForGood && restore(saved) != DONE;
    }
}
