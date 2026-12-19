package app.drawnway.navigation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class OffRoutePolicyTest {

	private static final double ACCURACY_BASED_DEVIATION = 120;

	private OffRoutePolicy policy;

	@Before
	public void setUp() {
		policy = new OffRoutePolicy();
	}

	@Test
	public void gpxMode_offRoute_neverRecalculates() {
		assertFalse(policy.shouldRecalculateOnOffRoute(true, false));
		assertFalse(policy.shouldRecalculateOnOffRoute(true, true));
	}

	@Test
	public void gpxMode_wrongDirection_neverRecalculates() {
		assertFalse(policy.shouldRecalculateOnWrongDirection(true, false));
		assertFalse(policy.shouldRecalculateOnWrongDirection(true, true));
	}

	@Test
	public void normalMode_offRoute_recalculatesUnlessDisabled() {
		assertTrue(policy.shouldRecalculateOnOffRoute(false, false));
		assertFalse(policy.shouldRecalculateOnOffRoute(false, true));
	}

	@Test
	public void normalMode_wrongDirection_recalculatesUnlessDisabled() {
		assertTrue(policy.shouldRecalculateOnWrongDirection(false, false));
		assertFalse(policy.shouldRecalculateOnWrongDirection(false, true));
	}

	@Test
	public void normalMode_usesCallerThreshold() {
		assertFalse(policy.isOffRoute(false, ACCURACY_BASED_DEVIATION, ACCURACY_BASED_DEVIATION));
		assertTrue(policy.isOffRoute(false, ACCURACY_BASED_DEVIATION + 1, ACCURACY_BASED_DEVIATION));
		// no hysteresis: back under the threshold means on-route at once
		assertFalse(policy.isOffRoute(false, 100, ACCURACY_BASED_DEVIATION));
	}

	@Test
	public void gpxMode_entersOffRouteOnlyAboveEnterDistance() {
		assertFalse(policy.isOffRoute(true, 50, ACCURACY_BASED_DEVIATION));
		assertTrue(policy.isOffRoute(true, 50.1, ACCURACY_BASED_DEVIATION));
	}

	@Test
	public void gpxMode_staysOffRouteBetweenExitAndEnterDistance() {
		assertTrue(policy.isOffRoute(true, 60, ACCURACY_BASED_DEVIATION));
		assertTrue(policy.isOffRoute(true, 45, ACCURACY_BASED_DEVIATION));
		assertTrue(policy.isOffRoute(true, 30, ACCURACY_BASED_DEVIATION));
	}

	@Test
	public void gpxMode_returnsOnRouteBelowExitDistance() {
		assertTrue(policy.isOffRoute(true, 60, ACCURACY_BASED_DEVIATION));
		assertFalse(policy.isOffRoute(true, 29.9, ACCURACY_BASED_DEVIATION));
		// and stays on-route in the dead band
		assertFalse(policy.isOffRoute(true, 45, ACCURACY_BASED_DEVIATION));
	}

	@Test
	public void gpxMode_jitterAroundOneDistance_doesNotFlap() {
		double[] jitter = {38, 42, 36, 44, 40, 35, 43};
		for (double d : jitter) {
			assertFalse(policy.isOffRoute(true, d, ACCURACY_BASED_DEVIATION));
		}
		assertTrue(policy.isOffRoute(true, 55, ACCURACY_BASED_DEVIATION));
		for (double d : jitter) {
			assertTrue(policy.isOffRoute(true, d, ACCURACY_BASED_DEVIATION));
		}
	}

	@Test
	public void gpxMode_thresholdIgnoresAccuracyBasedDeviation() {
		// 40 m is on-route whatever the accuracy-based value is, tiny or huge
		assertFalse(policy.isOffRoute(true, 40, 10));
		assertFalse(policy.isOffRoute(true, 40, 500));
		// 60 m is off-route even when the accuracy-based value would allow it
		assertTrue(policy.isOffRoute(true, 60, 500));
	}

	@Test
	public void reset_clearsOffRouteState() {
		assertTrue(policy.isOffRoute(true, 60, ACCURACY_BASED_DEVIATION));
		policy.reset();
		assertFalse(policy.isOffRoute(true, 40, ACCURACY_BASED_DEVIATION));
	}

	@Test
	public void leavingGpxMode_dropsHysteresisState() {
		assertTrue(policy.isOffRoute(true, 60, ACCURACY_BASED_DEVIATION));
		assertFalse(policy.isOffRoute(false, 40, ACCURACY_BASED_DEVIATION));
		assertFalse(policy.isOffRoute(true, 40, ACCURACY_BASED_DEVIATION));
	}
}
