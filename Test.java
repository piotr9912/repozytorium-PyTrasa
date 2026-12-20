package pl.piotr.pytrasa;
class Test {
 public static void main(String[] args){
 for(int i=0;i<Cards.data.length;i++){
 String[] c=Cards.data[i];
 if(!Cards.correct(i,c[3])||Cards.correct(i,"99"))throw new AssertionError();
 System.out.println(c[3]+" "+java.util.Base64.getEncoder().encodeToString(c[1].getBytes()));
 }
 }
}
