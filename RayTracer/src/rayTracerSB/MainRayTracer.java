package rayTracerSB;

import java.util.List;

public class MainRayTracer {

	public static void main(String[] args) {

		final int imageWidth = 1500;
		final double aspectRatio = 16.0 / 9.0;
		final int imageHeight = (int) (imageWidth / aspectRatio); // = 450
		
		 // --- Szene aufbauen ---
        List<Sphere> spheresInScene = List.of(
        	new Sphere(new Vector3( 0.0,  0.0, -1.0), 0.3, new Vector3(1, 0, 0), 0),  // Hauptkugel
            new Sphere(new Vector3(-1.0,  -0.6, -0.95), 0.4, new Vector3(0, 1, 0), 0.2),  // oben links,   nah
            new Sphere(new Vector3( 0.4, 0.2, -0.64), 0.08, new Vector3(0.1, 0.5, 1), 1),   // unten rechts, weit
            new Sphere(new Vector3( -1.0, 0.2, -1.36), 0.378, new Vector3(0, 1, 1), 0)
        );
        Light lightSource = new Light(new Vector3 (2, 1, -0.2), 0.28);

		Camera camera = new Camera(60, aspectRatio);
		RenderWindow renderWindow = new RenderWindow(imageWidth, imageHeight, "Java Raytracer");
		Renderer renderer = new Renderer(imageWidth, imageHeight, camera, renderWindow, spheresInScene, lightSource);

		renderer.startRendering();
	}
}
