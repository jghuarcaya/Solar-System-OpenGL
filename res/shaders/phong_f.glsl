#version 330 core

in vec3 vNormal;
in vec3 vFragPos;
in vec2 vTex;

out vec4 fragColor;

uniform sampler2D tex;
uniform vec3 lightPos;

void main() {

    vec3 N = normalize(vNormal);

    vec3 L = normalize(lightPos - vFragPos);

    vec3 ambient = 0.2 * texture(tex, vTex).rgb;

    float diff = max(dot(N, L), 0.0);
    vec3 diffuse = diff * texture(tex, vTex).rgb;

    fragColor = vec4(ambient + diffuse, 1.0);
}
