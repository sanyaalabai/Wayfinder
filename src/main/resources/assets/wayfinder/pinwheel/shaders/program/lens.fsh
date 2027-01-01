#version 150

uniform sampler2D DiffuseSampler0;
uniform float GameTime;
uniform int lensType;
uniform float aperture;

in vec2 texCoord;
out vec4 fragColor;

vec2 off=vec2(2,-2);

const float PI = 3.1415926535;

void main() {
    float apertureHalf = 0.5 * aperture * (PI / 180.0);
    float maxFactor = sin(apertureHalf);
    vec2 uv;
    vec2 xy = 2.0 * texCoord - 1.0;
    float d = length(xy);
    if (d < (2.0-maxFactor)) {
      d = length(xy * maxFactor);
      float z = sqrt(1.0 - d * d);
      float r = atan(d, z) / PI;
      float phi = atan(xy.y, xy.x);

      uv.x = r * cos(phi) + 0.5;
      uv.y = r * sin(phi) + 0.5;
    } else uv = texCoord;
    fragColor = texture2D(DiffuseSampler0, uv);
    float greyscale = dot(fragColor.rgb, vec3(0.299, 0.587, 0.114))*0.5;
    if (lensType==0) {
        fragColor=mix(fragColor,vec4(greyscale)*vec4(0.96,0.66,0.15,1),0.5);
    } else if (lensType==1) {
        vec2 texSize = vec2(textureSize(DiffuseSampler0, 0));
        fragColor.ra = texture2D(DiffuseSampler0, uv ).ra;
        fragColor.g = texture2D(DiffuseSampler0, uv - (off/texSize)).g;
        fragColor.b = texture2D(DiffuseSampler0, uv - 2.*(off/texSize)).b;
        fragColor=mix(fragColor,fragColor*vec4(0.75,0.15,0.96,1),0.5);
    }
    else if (lensType==2) fragColor=mix(fragColor,vec4(greyscale)*vec4(0.96,0.15,0.28,1),0.5);
    else if (lensType==3) fragColor=mix(fragColor,vec4(greyscale)*vec4(0.15,0.66,0.15,1),0.5);
}