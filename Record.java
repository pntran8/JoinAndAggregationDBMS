public class Record {
    // rec title (Ai-Recj) //Col1
    // rec name //Col2
    // red address?
    // random v

    private String col1;
    private String col2;
    private String address;
    private int randV;

    public Record(String col1, String col2, String address, int randV) {
        this.col1 = col1;
        this.col2 = col2;
        this.address = address;
        this.randV = randV;
    }

    public int getRandV() {
        return randV;
    }

    public String getCol1() {
        return col1;
    }

    public String getCol2() {
        return col2;
    }

    public String getAddress() {
        return address;
    }

}