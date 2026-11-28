package com.gathin.tvhome;

import static com.gathin.tvhome.FirstRunSteps.ALLOW_HOME;
import static com.gathin.tvhome.FirstRunSteps.ALLOW_HOME_RETRY;
import static com.gathin.tvhome.FirstRunSteps.DONE;
import static com.gathin.tvhome.FirstRunSteps.MY_LINE;
import static com.gathin.tvhome.FirstRunSteps.NEXT;
import static com.gathin.tvhome.FirstRunSteps.RETURNED;
import static com.gathin.tvhome.FirstRunSteps.SET_UP;
import static com.gathin.tvhome.FirstRunSteps.SKIP;
import static com.gathin.tvhome.FirstRunSteps.START;
import static com.gathin.tvhome.FirstRunSteps.WELCOME;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FirstRunStepsTest {
    @Test
    public void theWholeWayThrough() {
        int s = WELCOME;
        s = FirstRunSteps.next(s, NEXT, false);
        assertEquals(ALLOW_HOME, s);
        s = FirstRunSteps.next(s, NEXT, false);          // opens Settings, stays until the owner comes back
        assertEquals(ALLOW_HOME, s);
        s = FirstRunSteps.next(s, RETURNED, true);
        assertEquals(SET_UP, s);
        s = FirstRunSteps.next(s, NEXT, true);
        assertEquals(MY_LINE, s);
        s = FirstRunSteps.next(s, NEXT, true);
        assertEquals(START, s);
        s = FirstRunSteps.next(s, NEXT, true);
        assertEquals(DONE, s);
    }

    @Test
    public void comingBackWithTheHelperOffOffersTryAgainOrSkip() {
        assertEquals(ALLOW_HOME_RETRY, FirstRunSteps.next(ALLOW_HOME, RETURNED, false));
        assertEquals(ALLOW_HOME_RETRY, FirstRunSteps.next(ALLOW_HOME_RETRY, RETURNED, false));
        assertEquals(SET_UP, FirstRunSteps.next(ALLOW_HOME_RETRY, RETURNED, true));
        assertEquals(SET_UP, FirstRunSteps.next(ALLOW_HOME_RETRY, SKIP, false));
    }

    @Test
    public void aHelperAlreadyOnSkipsStepOne() {
        assertEquals(SET_UP, FirstRunSteps.next(WELCOME, NEXT, true));
    }

    @Test
    public void notNowOnMyLineStillGoesOn() {
        assertEquals(START, FirstRunSteps.next(MY_LINE, SKIP, false));
    }

    @Test
    public void skippingTheWelcomeEndsTheGuide() {
        assertEquals(DONE, FirstRunSteps.next(WELCOME, SKIP, false));
    }

    @Test
    public void aBadSavedStepStartsOver() {
        assertEquals(WELCOME, FirstRunSteps.restore(-3));
        assertEquals(WELCOME, FirstRunSteps.restore(99));
        assertEquals(MY_LINE, FirstRunSteps.restore(MY_LINE));
        assertEquals(ALLOW_HOME, FirstRunSteps.next(42, NEXT, false));
    }

    @Test
    public void doneStaysDoneAndHidesTheGuide() {
        assertEquals(DONE, FirstRunSteps.next(DONE, NEXT, false));
        assertFalse(FirstRunSteps.shouldShow(DONE, false));
        assertTrue(FirstRunSteps.shouldShow(SET_UP, false));
        assertFalse(FirstRunSteps.shouldShow(SET_UP, true));
    }
}
