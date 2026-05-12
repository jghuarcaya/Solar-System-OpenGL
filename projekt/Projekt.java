package projekt;

import static org.lwjgl.opengl.GL30.*;
import java.util.ArrayList;
import java.util.List;
import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.ShaderProgram;
import lenz.opengl.Texture;

public class Projekt extends AbstractOpenGLBase {

	private ShaderProgram phongShader;
	private ShaderProgram unlitShader;

	private int sphereVao, sphereVertexCount;
	private int moonVao, moonVertexCount;

	private float angle = 0;

	private int textureSun, textureEarth, textureMoon;

	public static void main(String[] args) {
		new Projekt().start("CG Projekt - Solarsystem", 800, 600);
	}

	@Override
	protected void init() {
		glEnable(GL_DEPTH_TEST);

		phongShader = new ShaderProgram("phong");
		unlitShader = new ShaderProgram("unlit");

		textureEarth = loadTexture("earth.jpeg", true);
		textureMoon = loadTexture("moon.jpeg", false);
		textureSun = loadTexture("sun.jpeg", true);

		createSphere(40, 40);
		loadMoonObj();
	}

	private int loadTexture(String path, boolean mipmap) {
		Texture t = new Texture(path);
		int id = t.getId();

		glBindTexture(GL_TEXTURE_2D, t.getId());
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

		if(mipmap) glGenerateMipmap(GL_TEXTURE_2D);
		return id;
	}

	@Override
	protected void update() {
		angle += 0.002f;
	}

	@Override
	protected void render() {
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

		Matrix4 view = new Matrix4().translate(0, 0, -12.0f);
		view.rotateX((float)Math.toRadians(5));
		Matrix4 proj = Matrix4.perspective(60, 800f/600f, 0.1f, 100f);

		glUseProgram(unlitShader.getId());
		glUniformMatrix4fv(glGetUniformLocation(unlitShader.getId(), "viewMatrix"), false, view.getValuesAsArray());
		glUniformMatrix4fv(glGetUniformLocation(unlitShader.getId(), "projMatrix"), false, proj.getValuesAsArray());
		Matrix4 sunMat = new Matrix4().scale(1.8f);
		drawObject(sunMat, textureSun, sphereVao, sphereVertexCount, unlitShader.getId());

		glUseProgram(phongShader.getId());
		glUniform3f(glGetUniformLocation(phongShader.getId(), "lightPos"), 0, 0, 0);
		glUniformMatrix4fv(glGetUniformLocation(phongShader.getId(), "viewMatrix"), false, view.getValuesAsArray());
		glUniformMatrix4fv(glGetUniformLocation(phongShader.getId(), "projMatrix"), false, proj.getValuesAsArray());


		Matrix4 earthOrbit = new Matrix4();
		earthOrbit.rotateY(angle);

		Matrix4 earthModel = new Matrix4(earthOrbit);
		earthModel.translate(7.5f, 0, 0);
		earthModel.rotateY(angle * 0.8f);
		earthModel.scale(0.7f);

		drawObject(earthModel, textureEarth, sphereVao, sphereVertexCount, phongShader.getId());

		Matrix4 moonModel = new Matrix4(earthModel);
		moonModel.rotateY(angle * 2.5f);
		moonModel.translate(1.5f, 0, 0);
		moonModel.scale(0.25f);

		drawObject(moonModel, textureMoon, moonVao, moonVertexCount, phongShader.getId());
	}

	private void drawObject(Matrix4 model, int textureId, int vaoId, int vCount, int shaderId) {
		glActiveTexture(GL_TEXTURE0);
		glBindTexture(GL_TEXTURE_2D, textureId);
		glUniform1i(glGetUniformLocation(shaderId, "tex"), 0);
		glUniformMatrix4fv(glGetUniformLocation(shaderId, "modelMatrix"), false, model.getValuesAsArray());
		glBindVertexArray(vaoId);
		glDrawArrays(GL_TRIANGLES, 0, vCount);
	}

	private void createSphere(int stacks, int slices) {
		List<Float> data = new ArrayList<>();
		for(int i = 0; i < stacks; i++) {
			float lat0 = (float) (Math.PI * (-0.5 + (double) (i) / stacks));
			float z0 = (float) Math.sin(lat0);
			float zr0 = (float) Math.cos(lat0);
			float lat1 = (float) (Math.PI * (-0.5 + (double) (i + 1) / stacks));
			float z1 = (float) Math.sin(lat1);
			float zr1 = (float) Math.cos(lat1);

			for(int j = 0; j < slices; j++) {
				float lng = (float) (2 * Math.PI * (double) (j) / slices);
				float x = (float) Math.cos(lng); float y = (float) Math.sin(lng);
				float lng1 = (float) (2 * Math.PI * (double) (j + 1) / slices);
				float x1 = (float) Math.cos(lng1); float y1 = (float) Math.sin(lng1);

				addVertex(data, x * zr0, y * zr0, z0,  (float)j/slices, (float)i/stacks);
				addVertex(data, x * zr1, y * zr1, z1,  (float)j/slices, (float)(i+1)/stacks);
				addVertex(data, x1 * zr0, y1 * zr0, z0, (float)(j+1)/slices, (float)i/stacks);
				addVertex(data, x1 * zr0, y1 * zr0, z0, (float)(j+1)/slices, (float)i/stacks);
				addVertex(data, x * zr1, y * zr1, z1,  (float)j/slices, (float)(i+1)/stacks);
				addVertex(data, x1 * zr1, y1 * zr1, z1, (float)(j+1)/slices, (float)(i+1)/stacks);
			}
		}
		float[] buffer = new float[data.size()];
		for(int i=0; i<data.size(); i++) buffer[i] = data.get(i);
		sphereVao = glGenVertexArrays();
		glBindVertexArray(sphereVao);
		int vbo = glGenBuffers();
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferData(GL_ARRAY_BUFFER, buffer, GL_STATIC_DRAW);
		glVertexAttribPointer(0, 3, GL_FLOAT, false, 8*4, 0);
		glEnableVertexAttribArray(0);
		glVertexAttribPointer(1, 3, GL_FLOAT, false, 8*4, 3*4);
		glEnableVertexAttribArray(1);
		glVertexAttribPointer(2, 2, GL_FLOAT, false, 8*4, 6*4);
		glEnableVertexAttribArray(2);
		sphereVertexCount = data.size() / 8;
	}

	private void addVertex(List<Float> data, float x, float y, float z, float u, float v) {
		data.add(x); data.add(y); data.add(z);
		data.add(x); data.add(y); data.add(z);
		data.add(u); data.add(v);
	}

	private void loadMoonObj() {
		List<Float> vertices = new ArrayList<>();
		try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("res/moon.obj"))) {
			String line;
			List<float[]> tempV = new ArrayList<>();
			while ((line = br.readLine()) != null) {
				String[] t = line.split("\\s+");
				if (t.length < 2) continue;

				if (t[0].equals("v")) {
					tempV.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
				} else if (t[0].equals("f")) {
					for (int i = 1; i <= 3; i++) {
						int idx = Integer.parseInt(t[i].split("/")[0]) - 1;
						float[] v = tempV.get(idx);

						vertices.add(v[0]); vertices.add(v[1]); vertices.add(v[2]);

						float length = (float)Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
						vertices.add(v[0]/length); vertices.add(v[1]/length); vertices.add(v[2]/length);
						vertices.add(i == 1 ? 0f : (i == 2 ? 1f : 0.5f));
						vertices.add(i == 1 ? 0f : (i == 2 ? 0f : 1f));
					}
				}
			}
		} catch (Exception e) { System.out.println("Error: " + e.getMessage()); }

		float[] data = new float[vertices.size()];
		for (int i = 0; i < vertices.size(); i++) data[i] = vertices.get(i);
		moonVertexCount = vertices.size() / 8;

		moonVao = glGenVertexArrays();
		glBindVertexArray(moonVao);
		int vbo = glGenBuffers();
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferData(GL_ARRAY_BUFFER, data, GL_STATIC_DRAW);


		glVertexAttribPointer(0, 3, GL_FLOAT, false, 8*4, 0);
		glEnableVertexAttribArray(0);
		glVertexAttribPointer(1, 3, GL_FLOAT, false, 8*4, 3*4);
		glEnableVertexAttribArray(1);
		glVertexAttribPointer(2, 2, GL_FLOAT, false, 8*4, 6*4);
		glEnableVertexAttribArray(2);
	}
}