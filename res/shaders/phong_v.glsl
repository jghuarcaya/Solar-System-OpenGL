#version 330 core

layout (location = 0) in vec3 position;
layout (location = 1) in vec3 normal;
layout (location = 2) in vec2 texCoord;

out vec3 vNormal;
out vec3 vFragPos;
out vec2 vTex;

uniform mat4 modelMatrix;
uniform mat4 viewMatrix;
uniform mat4 projMatrix;

void main() {

    vec4 worldPos = modelMatrix * vec4(position, 1.0);
    vFragPos = worldPos.xyz;

    vNormal = mat3(modelMatrix) * normal;

    vTex = texCoord;

    gl_Position = projMatrix * viewMatrix * worldPos;
}
