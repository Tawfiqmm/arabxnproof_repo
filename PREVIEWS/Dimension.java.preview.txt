package q.x.rtx.conf;

public class Dimension {
	int leftX = -1;
	int leftY = -1;
	int rightX = -1;
	int rightY = -1;
	public Dimension(){}
	public Integer getLeftX() {
		return leftX;
	}
	public void setLeftX(Integer leftX) {
		this.leftX = leftX;
	}
	public Integer getLeftY() {
		return leftY;
	}
	public void setLeftY(Integer leftY) {
		this.leftY = leftY;
	}
	public Integer getRightX() {
		return rightX;
	}
	public void setRightX(Integer rightX) {
		this.rightX = rightX;
	}
	public Integer getRightY() {
		return rightY;
	}
	public void setRightY(Integer rightY) {
		this.rightY = rightY;
	}
	public Dimension(int leftX, int rightX, int leftY, int rightY) {
		this.leftX = leftX;
		this.leftY = leftY;
		this.rightX = rightX;
		this.rightY = rightY;
	}
	public Dimension(int x, int y) {
		this.leftX = x;
		this.leftY = y;
		this.rightX = x;
		this.rightY = y;
	}
	public boolean fits(Integer x, Integer y) {
		if (!(leftX == -1 || rightX == -1)) {
			if (x != null && !(leftX <= x && x <= rightX))
				return false;
		}
		if (!(leftY == -1 || rightY == -1)) {
			if (y != null && !(leftY <= y && y <= rightY))
				return false;
		}
		return true;
	}
}
