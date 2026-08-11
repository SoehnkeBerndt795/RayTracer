package rayTracerSB;

public class Light {
	
	private Vector3 lightPosition;
	private double radius; 

	public Light(Vector3 lightPosition, double radius) {
		this.radius = radius;
		this.lightPosition = lightPosition;
	}
	
	public Vector3 getLightPosition() {
		return lightPosition;
	}
	
	public double getRadius() {
		return radius;
	}	
}

