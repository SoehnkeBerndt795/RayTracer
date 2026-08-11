package rayTracerSB;

public class Sphere {
	private Vector3 centerPosition;
	private double radius;
	private Vector3 materialColor;
	private double reflectivity; //0 max reflect | 1 nicht reflektierend
	
	public Sphere(Vector3 centralPosition, double radius, Vector3 materialColor, double reflectivity) {
		this.centerPosition = centralPosition;
		this.radius = radius;
		this.materialColor = materialColor;
		this.reflectivity = reflectivity;
	}
	
	/**
	 * Hit den keinsten positiven t-Wert zurück, bei dem der Strahl 
	 * die Kugel trifft oder -1.0 wenn kein Treffer.
	 */
	public double hitDistance(Ray ray) {
		Vector3 originToCenter = ray.getOrigin().subtract(centerPosition);
		double rayDirectionLengthSquared        = ray.getDirection().dot(ray.getDirection());
		double twiceRayProjectionOntoOffset     = 2.0 * originToCenter.dot(ray.getDirection());
		double offsetLengthSquaredMinusRadiusSq = originToCenter.dot(originToCenter) - radius * radius;

		double discriminant = twiceRayProjectionOntoOffset * twiceRayProjectionOntoOffset - 4 * rayDirectionLengthSquared * offsetLengthSquaredMinusRadiusSq;
		
		if(discriminant < 0) {
			return -1.0; //kein Treffer
		}
		
		//Kleinster positiver Treffer (Vorderseite der Kugel)
		double hitT = (-twiceRayProjectionOntoOffset - Math.sqrt(discriminant)) / (2.0 * rayDirectionLengthSquared);
		return hitT;
	}
	
	public Vector3 getMaterialColor() {
		return materialColor;
	}
	
	public double getReflectivity() {
		return reflectivity;
	}

	public Vector3 getCenterPosition() {
		return centerPosition;
	}
}

