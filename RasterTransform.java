import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

/**
 * Provides methods for applying mathematical transformations to raster images.
 * Uses transformation matrices to map image coordinates and inverse mapping
 * to determine the color of each pixel in the resulting image.
 */
public class RasterTransform {

	/**
	 * Stores the dimensions and minimum coordinates of a transformed image's
	 * bounding rectangle.
	 *
	 * @param width the width of the resulting image
	 * @param height the height of the resulting image
	 * @param minX the minimum transformed x-coordinate
	 * @param minY the minimum transformed y-coordinate
	 */
	public record ImageBounds(
		int width,
		int height,
		double minX,
		double minY
	) {}

	/**
	 * Applies an affine transformation to a raster image.
	 * Calculates the necessary output dimensions, adjusts the transformation
	 * to fit the output image, and uses inverse mapping to determine the
	 * source pixel corresponding to each output pixel.
	 *
	 * Uses nearest-neighbor interpolation to select source pixel colors.
	 * Pixels that map outside the original image remain transparent.
	 *
	 * @param image the original image to transform
	 * @param transformation the transformation matrix to apply
	 * @return a new BufferedImage containing the transformed image
	 */
	public static BufferedImage transform(BufferedImage image, TransformationMatrix transformation) {
		// Determine the dimensions and boundaries of the transformed image.
		ImageBounds bounds = calcBounds(image.getWidth(), image.getHeight(), transformation);

		// Create a transparent output image with the calculated dimensions.
		BufferedImage output = new BufferedImage(bounds.width(), bounds.height(), BufferedImage.TYPE_INT_ARGB);

		// Translate the transformed image so that its minimum coordinates align with the output's origin.
		TransformationMatrix boundsTranslation = new TransformationMatrix(new double[][] {{1, 0, -bounds.minX()}, {0, 1, -bounds.minY()}, {0, 0, 1}});

		// Combine the original transformation with the translation, then invert it for inverse mapping.
		TransformationMatrix finalTransformation = boundsTranslation.multiply(transformation);
		transformation = finalTransformation.inverse();

		double[] temp;

		// Iterate over every pixel in the output image.
		for(int i = 0; i < output.getWidth(); i++) {
			for(int j = 0; j < output.getHeight(); j++) {

				// Map the center of the output pixel back to its corresponding source coordinates.
				temp = transformation.transformPoint(i + 0.5 , j + 0.5);

				// Convert the source coordinates into integer pixel indices.
				int x = (int)Math.floor(temp[0]);
				int y = (int)Math.floor(temp[1]);

				// Only copy pixels whose source coordinates fall within the original image.
				if(x >= 0 && x < image.getWidth() && y >= 0 && y < image.getHeight()) {
					int color = image.getRGB(x, y);
					output.setRGB(i,j, color);
				}
			}
		}

		return output;
	}


	/**
	 * Calculates the bounding rectangle required to contain an image
	 * after applying a transformation.
	 *
	 * Transforms all four corners of the original image and determines
	 * the minimum and maximum x- and y-coordinates.
	 *
	 * @param width the original image width
	 * @param height the original image height
	 * @param transformation the transformation to evaluate
	 * @return an ImageBounds record containing the output dimensions and minimum coordinates
	 */
	public static ImageBounds calcBounds(int width, int height, TransformationMatrix transformation) {

		// The four corners of the original image, represented as coordinate pairs.
		double[][] corners = {
			{0, 0},
			{width, 0},
			{0, height},
			{width, height}
		};

		// Initialize the minimum and maximum coordinates.
		double maxX = Double.NEGATIVE_INFINITY;
		double minX = Double.POSITIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;

		double[] temp;

		// Transform each corner and update the bounding coordinates.
		for(int i = 0; i < 4; i ++) {
			temp = transformation.transformPoint(corners[i][0], corners[i][1]);

			maxX = Math.max(maxX, temp[0]);
			minX = Math.min(minX, temp[0]);
			maxY = Math.max(maxY, temp[1]);
			minY = Math.min(minY, temp[1]);
		}

		// Calculate the dimensions needed to contain the entire transformed image.
		return new ImageBounds(
			(int)Math.ceil(maxX-minX),
			(int)Math.ceil(maxY-minY),
			minX,
			minY
		);
	}

	public static BufferedImage centerImage(BufferedImage image, int width, int height) {
	    BufferedImage canvas = new BufferedImage(
	        width, height, BufferedImage.TYPE_INT_ARGB
	    );

	    Graphics2D g = canvas.createGraphics();

	    int x = (width - image.getWidth()) / 2;
	    int y = (height - image.getHeight()) / 2;

	    g.drawImage(image, x, y, null);
	    g.dispose();

	    return canvas;
}

	/**
	 * Runs the program.
	 * Currently used to generate frames for a slideshow.
	 *
	 * @param args command-line arguments (unused)
	 * @throws IOException if the image cannot be read or the output cannot be written
	 */
	public static void main(String[] args) throws IOException {
		BufferedImage original = ImageIO.read(new File("original.png"));

	

		BufferedImage current = original;

		// Original
		ImageIO.write(current, "png", new File("frame0.png"));

		// Scale by 1.5
		current = RasterTransform.transform(current,
		    TransformationMatrix.scaleXY(1.5));
		ImageIO.write(current, "png", new File("frame1.png"));

		// Rotate 45 degrees
		current = RasterTransform.transform(current,
		    TransformationMatrix.rotateCounter(Math.toRadians(45)));
		ImageIO.write(current, "png", new File("frame2.png"));

		// Apply X shear
		current = RasterTransform.transform(current,
		    TransformationMatrix.shearX(0.3));
		ImageIO.write(current, "png", new File("frame3.png"));

		// Reflect over the Y-axis
		current = RasterTransform.transform(current,
		    TransformationMatrix.reflectX());
		ImageIO.write(current, "png", new File("frame4.png"));

		// Scale down
		current = RasterTransform.transform(current,
		    TransformationMatrix.scaleXY(0.5));
		ImageIO.write(current, "png", new File("frame5.png"));

		// Rotate clockwise 90 degrees
		current = RasterTransform.transform(current,
		    TransformationMatrix.rotateClockwise(Math.toRadians(90)));
		ImageIO.write(current, "png", new File("frame6.png"));

		// Apply Y-direction shear
		current = RasterTransform.transform(current,
		    TransformationMatrix.shearY(0.3));
		ImageIO.write(current, "png", new File("frame7.png"));

		// Reflect over the X-axis
		current = RasterTransform.transform(current,
		    TransformationMatrix.reflectY());
		ImageIO.write(current, "png", new File("frame8.png"));

	}
}
