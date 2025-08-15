extern "C"
__global__ void mandelbrot(int *output, int width, int height, float xmin, float xmax, float ymin, float ymax, int maxIter) {
    int x = blockIdx.x * blockDim.x + threadIdx.x;
    int y = blockIdx.y * blockDim.y + threadIdx.y;
    if (x >= width || y >= height) return;

    float real = xmin + (xmax - xmin) * x / width;
    float imag = ymin + (ymax - ymin) * y / height;
    float zr = 0.0f, zi = 0.0f;
    int iter = 0;

    while (zr * zr + zi * zi < 4.0f && iter < maxIter) {
        float tmp = zr * zr - zi * zi + real;
        zi = 2.0f * zr * zi + imag;
        zr = tmp;
        iter++;
    }

    float norm = (float) iter / maxIter;
    int r = (int)(9 * (1 - norm) * norm * norm * norm * 255);
    int g = (int)(15 * (1 - norm) * (1 - norm) * norm * norm * 255);
    int b = (int)(8.5 * (1 - norm) * (1 - norm) * (1 - norm) * norm * 255);

    output[y * width + x] = (r << 16) | (g << 8) | b;
}
