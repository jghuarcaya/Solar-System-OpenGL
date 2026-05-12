#version 330 core

layout(location = 0) in vec3 position;
layout(location = 2) in vec2 texCoord;

out vec2 vTex;

uniform mat4 modelMatrix;
uniform mat4 viewMatrix;
uniform mat4 projMatrix;

void main() {
    vTex = texCoord;
    gl_Position = projMatrix * viewMatrix * modelMatrix * vec4(position, 1.0);
}
