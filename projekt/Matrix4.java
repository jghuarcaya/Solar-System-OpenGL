package projekt;

import java.util.Arrays;

public class Matrix4 {
	private float[] m = new float[16];

	public Matrix4() { identity(); }
	public Matrix4(Matrix4 other) { this.m = Arrays.copyOf(other.m, 16); }

	public Matrix4 identity() {
		Arrays.fill(m, 0);
		m[0] = m[5] = m[10] = m[15] = 1;
		return this;
	}

	public Matrix4 multiply(Matrix4 other) {
		float[] result = new float[16];
		float[] b = other.m;
		for (int row = 0; row < 4; row++) {
			for (int col = 0; col < 4; col++) {
				for (int k = 0; k < 4; k++) {
					result[row + col * 4] += m[row + k * 4] * b[k + col * 4];
				}
			}
		}
		this.m = result;
		return this;
	}

	public Matrix4 translate(float x, float y, float z) {
		Matrix4 t = new Matrix4();
		t.m[12] = x; t.m[13] = y; t.m[14] = z;
		return multiply(t);
	}

	public Matrix4 rotateY(float angle) {
		Matrix4 r = new Matrix4();
		float c = (float) Math.cos(angle);
		float s = (float) Math.sin(angle);
		r.m[0] = c; r.m[2] = -s; r.m[8] = s; r.m[10] = c;
		return multiply(r);
	}

	public Matrix4 rotateX(float angle) {
		Matrix4 r = new Matrix4();
		float c = (float) Math.cos(angle);
		float s = (float) Math.sin(angle);
		r.m[5] = c; r.m[6] = s; r.m[9] = -s; r.m[10] = c;
		return multiply(r);
	}

	public Matrix4 scale(float s) {
		Matrix4 sc = new Matrix4();
		sc.m[0] = s; sc.m[5] = s; sc.m[10] = s;
		return multiply(sc);
	}

	public static Matrix4 perspective(float fov, float aspect, float near, float far) {
		Matrix4 mat = new Matrix4();
		float tanHalfFov = (float) Math.tan(Math.toRadians(fov) / 2.0);
		mat.m[0] = 1.0f / (tanHalfFov * aspect);
		mat.m[5] = 1.0f / tanHalfFov;
		mat.m[10] = -(far + near) / (far - near);
		mat.m[11] = -1.0f;
		mat.m[14] = -(2.0f * far * near) / (far - near);
		mat.m[15] = 0;
		return mat;
	}

	public float[] getValuesAsArray() { return m; }
}