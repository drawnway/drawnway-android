package net.osmand.router;

import static org.junit.Assert.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

public class RouteCalculationProgressTest {

	/**
	 * The main thread cancels while the routing thread polls the flag in a tight loop. Without volatile
	 * the JIT may hoist the read and the loop never ends.
	 */
	@Test(timeout = 20_000)
	public void cancelIsVisibleToTheRoutingThread() throws InterruptedException {
		RouteCalculationProgress progress = new RouteCalculationProgress();
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch finished = new CountDownLatch(1);
		Thread worker = new Thread(() -> {
			started.countDown();
			long spins = 0;
			while (!progress.isCancelled) {
				spins++;
			}
			assertTrue(spins >= 0);
			finished.countDown();
		}, "test-routing-worker");
		worker.setDaemon(true);
		worker.start();
		assertTrue(started.await(5, TimeUnit.SECONDS));
		Thread.sleep(200); // let the loop get compiled
		progress.isCancelled = true;
		assertTrue("the worker did not see the cancel", finished.await(10, TimeUnit.SECONDS));
	}
}
