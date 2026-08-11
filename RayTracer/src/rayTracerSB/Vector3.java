package rayTracerSB;

public class Vector3 {
	
	public double x, y, z;
	
	//Konstruktoren
	public Vector3() {
		this.x = 0;
		this.y = 0;
		this.z = 0;
	}
	
	public Vector3(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}
	
	// ---Grundrechenarten---
	
	public Vector3 add(Vector3 otherVec) {
		return new Vector3(x + otherVec.x, y + otherVec.y, z + otherVec.z);
	}
	
	public Vector3 subtract(Vector3 otherVec) {
		return new Vector3(x - otherVec.x, y - otherVec.y, z - otherVec.z);
	}
	
	public Vector3 scale(double scaleFactor) {
		return new Vector3(x * scaleFactor, y * scaleFactor, z * scaleFactor);
	}

	public Vector3 negate() {
	
	return new Vector3(-x, -y, -z);
	}
	
	//---Vectoroperationen---
	
	public double dot(Vector3 dotVec) {
		return (x * dotVec.x + y * dotVec.y + z * dotVec.z);
	}
	
	public Vector3 cross(Vector3 crossVec) {
		return new Vector3(
		y * crossVec.z - z * crossVec.y,
		z * crossVec.x - x * crossVec.z,
		x * crossVec.y - y * crossVec.x
		);
	}
	
	public double length() {
		return Math.sqrt(x*x + y * y + z * z);
	}
	
	public Vector3 normalize() {
		double length = length();
		return new Vector3(x / length, y / length, z / length);
	}
	
	 @Override
	    public String toString() {
	        return "Vec3(" + x + ", " + y + ", " + z + ")";
	    }
}

