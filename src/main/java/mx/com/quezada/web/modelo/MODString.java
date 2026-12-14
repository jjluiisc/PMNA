package mx.com.quezada.web.modelo;

public class MODString {
    private String value;
    private int len;

    public MODString (String value, int len) {
        this.value = value;
        this.len = len;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getValue() {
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
        return value;
    }
}
