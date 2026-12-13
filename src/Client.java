void main(){
    String string = "GET / HTTP/1.1 ";
    String[] str = string.split(" ");

    for (int i = 0; i < str.length; i++) {
        System.out.println(str[i]);
    };
  };
