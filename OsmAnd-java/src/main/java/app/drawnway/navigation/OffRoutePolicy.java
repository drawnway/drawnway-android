package app.drawnway.navigation;

/**
 * Decides when the driver is off the route and whether that may trigger a recalculation.
 *
 * <p>In GPX-follow mode the route is the imported line: the deviation thresholds are fixed
 * (independent of GPS accuracy), use hysteresis to avoid flapping, and a recalculation is never
 * allowed. In any other mode the caller's threshold and settings apply unchanged.
 *
 * <p>Not thread-safe. The only mutable state is one flag, and the caller must guard it with the
 * same lock that guards its own deviation state.
 */
public final class OffRoutePolicy {

	/** Distance to the line above which the driver is off-route in GPX-follow mode. */
	public static final float GPX_ENTER_OFF_ROUTE_METERS = 50f;
	/** Distance to the line below which the driver is back on-route in GPX-follow mode. */
	public static final float GPX_EXIT_OFF_ROUTE_METERS = 30f;

	private boolean gpxOffRoute;

	/**
	 * @param gpxMode                  true when navigation follows an imported GPX line
	 * @param distanceToRouteMeters    distance from the current fix to the route line
	 * @param defaultAllowedDeviation  threshold to use outside GPX mode (accuracy based)
	 */
	public boolean isOffRoute(boolean gpxMode, double distanceToRouteMeters, double defaultAllowedDeviation) {
		if (!gpxMode) {
			gpxOffRoute = false;
			return distanceToRouteMeters > defaultAllowedDeviation;
		}
		if (gpxOffRoute) {
			gpxOffRoute = distanceToRouteMeters >= GPX_EXIT_OFF_ROUTE_METERS;
		} else {
			gpxOffRoute = distanceToRouteMeters > GPX_ENTER_OFF_ROUTE_METERS;
		}
		return gpxOffRoute;
	}

	public boolean shouldRecalculateOnOffRoute(boolean gpxMode, boolean offRouteRecalcDisabled) {
		return !gpxMode && !offRouteRecalcDisabled;
	}

	public boolean shouldRecalculateOnWrongDirection(boolean gpxMode, boolean wrongDirectionRecalcDisabled) {
		return !gpxMode && !wrongDirectionRecalcDisabled;
	}

	public void reset() {
		gpxOffRoute = false;
	}
}
