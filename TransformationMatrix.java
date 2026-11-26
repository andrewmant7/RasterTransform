
import java.util.Arrays;

/**
 * Represents a 3x3 transformation matrix used to perform affine
 * transformations on two-dimensional coordinates.
 *
 * Supports matrix multiplication, point transformation, and the
 * matrix operations required to calculate an inverse.
 */
public class TransformationMatrix {
	private double[][] matrix;

	/**
	 * Constructs a transformation matrix.
	 *
	 * @param matrix the 3x3 array of matrix values
	 * @throws IllegalArgumentException if the supplied matrix is not 3x3
	 */
	public TransformationMatrix(double[][] matrix) {
		if (matrix.length != 3) {
			throw new IllegalArgumentException("Matrix must have 3 rows.");
		}

		for(double[] row : matrix) {
			if (row.length != 3) {
				throw new IllegalArgumentException("Matrix must have 3 columns.");
			}
		}

		this.matrix = matrix;
	}

	/**
	 * Applies this transformation matrix to a two-dimensional point.
	 * The point is represented using homogeneous coordinates (x, y, 1).
	 *
	 * @param x the original x-coordinate
	 * @param y the original y-coordinate
	 * @return an array containing the transformed x- and y-coordinates
	 */
	public double[] transformPoint(double x, double y) {
		double newX = matrix[0][0] * x + matrix[0][1] * y + matrix[0][2];
    	double newY = matrix[1][0] * x + matrix[1][1] * y + matrix[1][2];

    	return new double[] {newX, newY};
	}

	/**
	 * Generates a transformation matrix that rotates an image counterclockwise by theta.
	 * 
	 * @param theta the angle of rotation in radians
	 * @return a new TransformationMatrix containing the rotation
	 */
	public static TransformationMatrix rotateCounter(double theta) {
		return rotateClockwise(-theta);

	}

	/**
	 * Generates a transformation matrix that rotates an image clockwise by theta.
	 * 
	 * @param theta the angle of rotation in radians
	 * @return a new TransformationMatrix containing the rotation
	 */
	public static TransformationMatrix rotateClockwise(double theta) {
		double[][] matrix = {
			{Math.cos(theta), -Math.sin(theta), 0},
			{Math.sin(theta), Math.cos(theta), 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}


	/**
	 * Generates a transformation matrix that reflects an image over the y-axis.
	 * 
	 * @return a new TransformationMatrix containing the reflection.
	 */
	public static TransformationMatrix reflectY() {
		double[][] matrix = {
			{1, 0, 0},
			{0, -1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that reflects an image over the x-axis.
	 * 
	 * @return a new TransformationMatrix containing the reflection
	 */
	public static TransformationMatrix reflectX() {
		double[][] matrix = {
			{-1, 0, 0},
			{0, 1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that reflects an image over the origin.
	 * 
	 * @return a new TransformationMatrix containing the reflection
	 */
	public static TransformationMatrix reflectOrigin() {
		double[][] matrix = {
			{-1, 0, 0},
			{0, -1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that reflects an image over y=x.
	 * 
	 * @return a new TransformationMatrix containing the reflection
	 */
	public static TransformationMatrix reflectYeX() {
		double[][] matrix = {
			{0, 1, 0},
			{1, 0, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that reflects an image over y=mx.
	 * 
	 * @param m the slope of the line of reflection
	 * @return a new TransformationMatrix containing the reflection
	 */
	public static TransformationMatrix reflectMX(double m) {
		m = -m;
		double[][] matrix = {
			{(Math.pow(m, 2) - 1)/(Math.pow(m, 2) + 1), (2 * m)/(Math.pow(m, 2) + 1), 0},
			{2 * m/(Math.pow(m, 2) + 1), (1 - Math.pow(m, 2))/(Math.pow(m, 2) + 1), 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that shears an image in the x-direction with a factor of k.
	 * 
	 * @param k the shear factor
	 * @return a new TransformationMatrix containing the shear
	 */
	public static TransformationMatrix shearX(double k) {
		double[][] matrix = {
			{1, -k, 0},
			{0, 1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that shears an image in the y-direction with a factor of k.
	 * 
	 * @param k the shear factor
	 * @return a new TransformationMatrix containing the shear
	 */
	public static TransformationMatrix shearY(double k) {
		double[][] matrix = {
			{1, 0, 0},
			{-k, 1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that shears an image in both the x-direction and y-direction with a factor of k.
	 * It should be noted that if |k| > 1, the shear will produce an orientation-reversing transformation, 
	 * and the transformation fails if |k| == 1 because the inverse does not exist.
	 * 
	 * @param k the shear factor
	 * @return a new TransformationMatrix containing the shear
	 */
	public static TransformationMatrix shearXY(double k) {
		double[][] matrix = {
			{1, -k, 0},
			{-k, 1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that scales an image in the x-direction by a factor of k.
	 * 
	 * @param k the scale factor
	 * @return a new TransformationMatrix containing the scale
	 */
	public static TransformationMatrix scaleX(double k) {
		double[][] matrix = {
			{k, 0, 0},
			{0, 1, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that scales an image in the y-direction by a factor of k.
	 * 
	 * @param k the scale factor
	 * @return a new TransformationMatrix containing the scale
	 */
	public static TransformationMatrix scaleY(double k) {
		double[][] matrix = {
			{1, 0, 0},
			{0, k, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Generates a transformation matrix that scales an image in both the x-direction and y-direction by a factor of k.
	 * 
	 * @param k the scale factor
	 * @return a new TransformationMatrix containing the scale
	 */
	public static TransformationMatrix scaleXY(double k) {
		double[][] matrix = {
			{k, 0, 0},
			{0, k, 0},
			{0, 0, 1}
		};
		return new TransformationMatrix(matrix);
	}

	/**
	 * Multiplies this matrix by another transformation matrix.
	 * Matrix multiplication order matters: the right-hand matrix
	 * represents the transformation applied first.
	 *
	 * @param other the matrix to multiply this matrix by
	 * @return a new matrix containing the product
	 */
	public TransformationMatrix multiply(TransformationMatrix other) {
		double[][] result = new double[3][3];
		for(int i = 0; i < 3; i++) {
			for(int j = 0; j < 3; j++) {
				double sum = 0.0;
				for(int k = 0; k < 3; k++) {
					// Calculate the dot product of the corresponding row and column.
					sum += this.matrix[i][k] * other.matrix[k][j];
				}
				result[i][j] = sum;
			}
		}
		return new TransformationMatrix(result);
	}

	/**
	 * Calculates the determinant of this 3x3 matrix using cofactor
	 * expansion along the first row.
	 *
	 * @return the determinant of the matrix
	 */
	public double determinant() {
		return matrix[0][0] * (matrix[1][1] * matrix[2][2] - matrix[1][2] * matrix[2][1])
         - matrix[0][1] * (matrix[1][0] * matrix[2][2] - matrix[1][2] * matrix[2][0])
         + matrix[0][2] * (matrix[1][0] * matrix[2][1] - matrix[1][1] * matrix[2][0]);
	}

	/**
	 * Calculates the cofactor matrix by finding the signed determinant
	 * of each element's corresponding 2x2 minor matrix.
	 *
	 * @return a new matrix containing the cofactors
	 */
	public TransformationMatrix cofactorMatrix() {
	    double[][] result = new double[3][3];

	    result[0][0] =  matrix[1][1] * matrix[2][2] - matrix[1][2] * matrix[2][1];
	    result[0][1] = -(matrix[1][0] * matrix[2][2] - matrix[1][2] * matrix[2][0]);
	    result[0][2] =  matrix[1][0] * matrix[2][1] - matrix[1][1] * matrix[2][0];

	    result[1][0] = -(matrix[0][1] * matrix[2][2] - matrix[0][2] * matrix[2][1]);
	    result[1][1] =  matrix[0][0] * matrix[2][2] - matrix[0][2] * matrix[2][0];
	    result[1][2] = -(matrix[0][0] * matrix[2][1] - matrix[0][1] * matrix[2][0]);

	    result[2][0] =  matrix[0][1] * matrix[1][2] - matrix[0][2] * matrix[1][1];
	    result[2][1] = -(matrix[0][0] * matrix[1][2] - matrix[0][2] * matrix[1][0]);
	    result[2][2] =  matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];

	    return new TransformationMatrix(result);
	}

	/**
	 * Transposes this matrix by swapping its rows and columns.
	 *
	 * @return a new matrix containing the transposed values
	 */
	public TransformationMatrix transpose() {
		double[][] result = new double[3][3];

		for(int i = 0; i < 3; i++) {
			for(int j = 0; j < 3; j++) {
				result[i][j] = matrix[j][i];
			}
		}

		return new TransformationMatrix(result);
	}

	/**
	 * Calculates the inverse of this matrix using the adjugate
	 * matrix divided by the determinant.
	 *
	 * A matrix with a determinant of zero has no inverse. A small
	 * tolerance is used to account for floating-point precision.
	 *
	 * @return a new matrix containing the inverse
	 * @throws ArithmeticException if the matrix has no inverse
	 */
	public TransformationMatrix inverse() {
		double det = determinant();
		if(Math.abs(det) < 1e-10) throw new ArithmeticException("Inverse does not exist.");

		// The adjugate is the transpose of the cofactor matrix.
		TransformationMatrix adj = cofactorMatrix().transpose();

		// Divide every element of the adjugate by the determinant.
		for(int i = 0; i < 3; i++) {
			for(int j = 0; j < 3; j++) {
				adj.matrix[i][j] /= det;
			}
		}
		return adj;
	}

	/**
	 * Returns a string representation of the matrix.
	 *
	 * @return the matrix values formatted as a nested array
	 */
	@Override
	public String toString() {
		return Arrays.deepToString(matrix);
	}
}
