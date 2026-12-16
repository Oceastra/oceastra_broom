#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texCoord0;
out vec4 vertexColor;

void main() {
    // Position 是观察空间坐标
    // ModelViemMat * vec4(Position, 1.0) 可能是补上了摄像机的旋转？
    // gl_Position 裁剪空间坐标
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    vertexColor = Color;
}