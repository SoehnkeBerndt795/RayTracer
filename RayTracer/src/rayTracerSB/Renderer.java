package rayTracerSB;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Renderer {

	private final int imageWidth;
	private final int imageHeight;
	private final Camera camera;
	private final RenderWindow renderWindow;
	private final List<Sphere> spheresInScene;
	private final Light lightSource;
	private int samplesPerPixel = 16;
	private int shadowSamples = 32;

	public Renderer(int imageWidth, int imageHeight, Camera camera, RenderWindow renderWindow,
			List<Sphere> spheresInScene, Light lightSource) {
		this.imageWidth = imageWidth;
		this.imageHeight = imageHeight;
		this.camera = camera;
		this.renderWindow = renderWindow;
		this.spheresInScene = spheresInScene;
		this.lightSource = lightSource;
	}

	/** Startet das Rendering in einem eigenen Thread (Fenster bleibt responsiv) */
	public void startRendering() {

		int availableCores = Runtime.getRuntime().availableProcessors();
		ExecutorService threadPool = Executors.newFixedThreadPool(availableCores);
		System.out.println("Rendering mit " + availableCores + " Threads gestartet...");

		// Jede Zeile wird als eigene Aufgabe eingerichtet
		for (int pixelY = 0; pixelY < imageHeight; pixelY++) {
			final int currentRow = pixelY; // Lambda braucht eine Finale Variable

			threadPool.submit(() -> {
				Vector3[] rowColors = new Vector3[imageWidth];

				for (int pixelX = 0; pixelX < imageWidth; pixelX++) {
					Vector3 pixelColorFinal = new Vector3(0, 0, 0);
					for (int s = 0; s < samplesPerPixel; s++) {
						double u = (pixelX + ThreadLocalRandom.current().nextDouble(0.0, 1.0)) / (imageWidth - 1);
						double v = (currentRow + ThreadLocalRandom.current().nextDouble(0.0, 1.0)) / (imageHeight - 1);
						Ray ray = camera.getRayForPixel(u, v);
						pixelColorFinal = pixelColorFinal.add(checkOnHit(ray));
					}
					rowColors[pixelX] = pixelColorFinal.scale(1.0 / samplesPerPixel);
				}

				// Nur EINMAL pro Zeile in den RenderWindow schreiben
				synchronized (renderWindow) {
					for (int x = 0; x < imageWidth; x++) {
						renderWindow.setPixel(x, currentRow, rowColors[x]);
					}

					// Refresh nur gelegentlich (weniger Overhead)
					if (currentRow % 10 == 0 || currentRow == imageHeight - 1) {
						renderWindow.refresh();
					}
				}

			});
		}

		// Warten bis alle Threads fertig sind (in eigenem Thread damit Fenster
		// responsiv bleibt)
		Thread waitingThread = new Thread(() -> {
			threadPool.shutdown();
			try {
				threadPool.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
				synchronized (renderWindow) {
					renderWindow.refresh();
				}
				System.out.println("Rendering fertig!");
			} catch (InterruptedException e) {
				System.err.println("Rendering unterbrochen: " + e.getMessage());
			}
		});

		waitingThread.start();
	}

	/** Bei Hit Weiß, kein Hit = schwarz */
	private Vector3 checkOnHit(Ray ray) {
		if (ray.getMaxBounce() <= 0 || ray.getReflectiviPower() <= 0) {
			return new Vector3(0, 0, 0);
		}
		Sphere hittedSphere = null;
		double hitT = 0.0;
		double nearestHitDistance = Double.MAX_VALUE;
		// Alle Kugeln testen - nächste gewinnt

		for (Sphere sphere : spheresInScene) {
			hitT = sphere.hitDistance(ray);
			if (hitT > 0.0 && hitT < nearestHitDistance) { // Ray trifft Sphere
				nearestHitDistance = hitT;
				hittedSphere = sphere;
			}
		}
		if (hittedSphere != null) {
			return calcShade(ray, nearestHitDistance, lightSource.getLightPosition(), hittedSphere);
		} else {
			return new Vector3(0, 0, 0);
		}
	}

	private Vector3 calcShade(Ray ray, double hitT, Vector3 lightPosition, Sphere hittedSphere) {

		Vector3 hitPoint = ray.pointOnRay(hitT);
		Vector3 directionToLight = lightPosition.subtract(hitPoint).normalize();
		Vector3 surfaceNormal = hitPoint.subtract(hittedSphere.getCenterPosition()).normalize();

		double winkel = Math.max(0.0, surfaceNormal.dot(directionToLight));
		double shadowFactor = calcShadowFactor(hitPoint, lightPosition, surfaceNormal);
		double finalBrightness = winkel * (1.0 - shadowFactor);
		Vector3 ownColor = hittedSphere.getMaterialColor().scale(finalBrightness);

		// Reflexion nur wenn Kugel reflektiv ist
		if (ray.getMaxBounce() > 0 && ray.getReflectiviPower() > 0) {
			// Neuen Reflexionsstrahl erstellen — original Ray bleibt unberührt!
			double dotProduct = ray.getDirection().dot(surfaceNormal);
			Vector3 reflectedDirection = ray.getDirection().subtract(surfaceNormal.scale(2.0 * dotProduct));
			Vector3 reflectedOrigin = hitPoint.add(surfaceNormal.scale(0.001)); // Shadow Acne Offset
			Ray reflectionRay = new Ray(reflectedOrigin, reflectedDirection,
					(ray.getReflectiviPower() - (hittedSphere.getReflectivity())), ray.getMaxBounce() - 1);

			// Rekursiv die reflektierte Farbe holen
			//Vector3 reflectedColor = checkOnHit(reflectionRay);
			Vector3 reflectedColor = checkOnHit(reflectionRay);


			// Eigene Farbe + Reflexionsfarbe mischen
			double reflectivity = hittedSphere.getReflectivity();
			//return ownColor.add(reflectedColor.scale(reflectivity));
			return ownColor.scale(1.0 - reflectivity).add(reflectedColor.scale(reflectivity));
		}

		return ownColor;
	}

	private boolean checkIfInShadow(Ray shadowRay, Vector3 hitPoint, Vector3 lightPosition) {
		double distanceToLight = lightPosition.subtract(hitPoint).length();

		for (Sphere sphere : spheresInScene) {
			double shadowHitT = sphere.hitDistance(shadowRay);
			// if (sphere.hitDistance(shadowRay) > 0.0 && shadowHitT < distanceToLight) {
			if (shadowHitT > 0.001 && shadowHitT < distanceToLight) { // 0.001 verhindert "Shadow Acne"
				return true;
			}
		}
		return false;
	}

	private double calcShadowFactor(Vector3 hitPoint, Vector3 lightPosition, Vector3 surfaceNormal) {
		int shadowHits = 0;
		for (int i = 0; i < shadowSamples; i++) {
			double offsetX = ThreadLocalRandom.current().nextDouble(-lightSource.getRadius(), lightSource.getRadius());
			double offsetY = ThreadLocalRandom.current().nextDouble(-lightSource.getRadius(), lightSource.getRadius());
			double offsetZ = ThreadLocalRandom.current().nextDouble(-lightSource.getRadius(), lightSource.getRadius());

			Vector3 randomLightPos = lightPosition.add(new Vector3(offsetX, offsetY, offsetZ));
			Vector3 directionToLight = randomLightPos.subtract(hitPoint).normalize();
			Ray shadowRay = new Ray(hitPoint.add(surfaceNormal.scale(0.001)), directionToLight);

			if (checkIfInShadow(shadowRay, hitPoint, randomLightPos)) {
				shadowHits++;
			}
		}
		return (double) shadowHits / shadowSamples;
	}
}

