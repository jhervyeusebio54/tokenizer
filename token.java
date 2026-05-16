public class token {
    private final String value;
    private final tokentype type;

    public token(String value, tokentype type) {
        this.value = value;
        this.type  = type;
    }

    public String getValue(){
         return value;
         }
    public tokentype getType(){ 
        return type;
      }

    @Override
    public String toString() {
        return String.format("[%-12s] -> %s", type, value);
    }
}