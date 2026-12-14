package mx.com.quezada.web.modelo;

public class MODInteger {
    private Integer value;
    private int len;

    public MODInteger (Integer value, int len) {
        this.value = value;
        this.len = len;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }

    public void setLen(int len) {
        this.len = len;
    }

    public int getLen() {
        return len;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
