package rayTracerSB;

public class Ray {

	private Vector3 origin;
	private Vector3 direction;
	private double reflectiviPower;
	private int maxBounce;
	
	public Ray(Vector3 origin, Vector3 direction) {
		this.origin = origin;
		this.direction = direction;
		reflectiviPower = 1;
		maxBounce = 5;
	}
	
	public Ray(Vector3 origin, Vector3 direction, double reflectiviPower, int maxBounce) {
		this.origin = origin;
		this.direction = direction;
		this.reflectiviPower = reflectiviPower;
		this.maxBounce = maxBounce;
	}
	
	/**
	 * Berechnet den Punkt auf dem Strahl an der Stelle t,
	 * P(t) = origin + t* direction
	 */
	public Vector3 pointOnRay(double t) {
		return origin.add((direction).scale(t));
	}
	
	public double getReflectiviPower() {
		return reflectiviPower;
	}

	public Vector3 getOrigin() {
		return origin;
	}

	public Vector3 getDirection() {
		return direction;
	}

	public int getMaxBounce() {
		return maxBounce;
	}

	public void setDirection(Vector3 direction) {
		this.direction = direction;
	}
}

