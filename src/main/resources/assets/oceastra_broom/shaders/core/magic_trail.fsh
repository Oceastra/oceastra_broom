#version 150

uniform sampler2D Sampler0;  // 纹理采样器，它并不存储颜色数据，而是指向一张 2D 纹理图片

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    // 1. 计算到中心线的距离（0=中心，1=边缘）
    float distToCenter = abs(texCoord0.y - 0.5) * 2.0;

    // 2. 核心层：窄而浓，用较快的衰减
    float coreWidth = 0.3;          // 核心半径占比（30% 圆柱宽度）
    float coreSharpness = 8.0;      // 衰减锐度
    float core = exp(-pow(distToCenter / coreWidth, 2.0) * coreSharpness);

    // 3. 雾层：宽而淡，用缓慢衰减
    float mistWidth = 0.9;          // 雾气覆盖到接近边缘
    float mistSharpness = 1.5;
    float mist = exp(-pow(distToCenter / mistWidth, 2.0) * mistSharpness);

    // 4. 合并：核心不透明，雾层半透明且更亮
    float coreAlpha = core;                          // 核心不透明度
    float mistAlpha = mist * 0.5;                    // 雾气最大不透明度 30%
    vec3 coreColor = vertexColor.rgb;                // 核心颜色（金色）
    vec3 mistColor = vec3(1.0, 0.95, 0.7);          // 雾气颜色（淡金/白）

    // alpha 是不透明度
    // 最终颜色 = 核心颜色 * 核心不透明度 + 雾气颜色 * 雾气不透明度
    vec3 finalColor = coreColor * coreAlpha + mistColor * mistAlpha;
    // 最终 alpha = 核心 alpha + 雾气 alpha（两者叠加）
    float finalAlpha = min(coreAlpha + mistAlpha, 1.0);

    // 5. 乘上纹理采样（你的光带纹理仍然提供细节）
    vec4 texColor = texture(Sampler0, texCoord0);
    fragColor = vec4(finalColor * texColor.rgb, finalAlpha * texColor.a);
}