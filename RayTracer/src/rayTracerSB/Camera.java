package rayTracerSB;

public class Camera {

	private Vector3 cameraPosition;
	private Vector3 viewportTopLeftCorner;
	private Vector3 viewportHorizontalEdge;
	private Vector3 viewportVerticalEdge;

	/**
	 * @param verticalFieldOfViewDegrees Vertikaler Öffnungswinkel in Grad (z.B. 90)
	 * @param aspectRatio                Breite / Höhe (z.B. 16.0/9.0)
	 */
	public Camera(double verticalFieldOfViewDegrees, double aspectRatio) {
		double fielOfViewRadians = Math.toRadians(verticalFieldOfViewDegrees);
		double viewportHalfHeight = Math.tan(fielOfViewRadians / 2.0);
		double viewportHalfWidth = aspectRatio * viewportHalfHeight;

		// Kamera sitzt im Ursprung, schaut in -Z Richtung
		cameraPosition = new Vector3(0, 0, 0);

		// Die Ecke oben-links des Viewports (1 Einheit vor der Kamera)
		viewportTopLeftCorner = new Vector3(-viewportHalfWidth, viewportHalfHeight, -1.0);
		viewportHorizontalEdge = new Vector3(2 * viewportHalfWidth, 0, 0);
		viewportVerticalEdge = new Vector3(0, -2 * viewportHalfHeight, 0);
	}

	/**
	 * Erzeugt einen Strahl durch den Viewport-Punkt (u, v). u, v liegen jeweils im
	 * Bereich [0.0 ... 1.0] (0,0) = oben links, (1,1) = unten rechts
	 */

	public Ray getRayForPixel(double x, double y) {
		Vector3 pixelOnViewport = viewportTopLeftCorner.add(viewportHorizontalEdge.scale(x))
				.add(viewportVerticalEdge.scale(y));
		Vector3 rayDirection = pixelOnViewport.subtract(cameraPosition);
		return new Ray(cameraPosition, rayDirection);
	}
}

