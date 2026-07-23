import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
class Product{
    String name;
    int age;
    LocalDate date;
    int year;
    String product_name;
    double price;
    int quantity;
    public Product(String name, int age, LocalDate date, String product_name, double price, int quantity,int year){
        this.name = name;
        this.age = age;
        this.date = date;
        this.product_name = product_name;
        this.price = price;
        this.quantity = quantity;
        this.year = year;
    }
    public String getName(){
        return name;
    }
    public int getAge(){
        return age;
    }
    public LocalDate getDate(){
        return date;
    }
    public String getProductName(){
        return product_name;
    }
    public double getPrice(){
        return price;
    }
    public int getQuantity(){
        return quantity;
    }
    public int getYear(){
        return year;
    }
}
public class lab3{
    static Stream<Product> parse(String fileName){
        try{
            return Files.lines(Paths.get(fileName))
                    .skip(1)
                    .map(line->{
                        String[] parts = line.split(",");
                        return new Product(
                                parts[0].trim(),
                                Integer.parseInt(parts[1].trim()),
                                LocalDate.parse(parts[2].trim()),
                                parts[3].trim(),
                                Double.parseDouble(parts[4].trim()),
                                Integer.parseInt(parts[5].trim()),
                                Integer.parseInt(parts[2].trim().split("-")[0])


                        );
                    });


        }
        catch(Exception e){
            System.err.println(e);
            return Stream.empty();
        }
    }

    public static void main(String[] args) {
        String filename = args[0];
        int questionNo = Integer.parseInt(args[1]);
        switch (questionNo) {
            case 1:
                int totalQuantity= parse(filename)
                        .filter(c->c.getName().startsWith("A"))
                        .mapToInt(p->p.getQuantity())
                        .sum();
                System.out.println(totalQuantity);
                break;
                case 2:
                    double maxPrice = parse(filename)
                            .mapToDouble(Product::getPrice)
                            .max()
                            .orElse(0);
                    System.out.print(maxPrice);
                    break;
                    case 3:
                      String date= parse(filename)
                                .collect(Collectors.groupingBy(c->c.getName() + "|" + c.getDate(),Collectors.summingDouble(c->c.getQuantity()*c.getPrice())))
                                .entrySet().stream()
                                .max(Map.Entry.comparingByValue())
                                .map(e->e.getKey().split("\\|")[1])
                                .orElse("");
                      System.out.println(date);

                        break;
                        case 4:
                          String name=  parse(filename)
                                    .filter(c->c.getYear()<2000)
                                    .collect(Collectors.groupingBy(c->c.getProductName(),Collectors.counting()))
                                    .entrySet().stream()
                                    .max(Map.Entry.comparingByValue())
                                    .map(Map.Entry::getKey)
                                    .orElse("");
                            System.out.println(name);
                            break;
                            case 5:
                                //What was the most popular product among teens considering the number of transactions
                                //with that item?
                                parse(filename)
                                        .collect(Collectors.groupingBy(c->c.getName(), Collectors.averagingInt(c->c.getAge())))
                                        .entrySet().stream()
                                        .min(Map.Entry.comparingByValue())
                                        .map(Map.Entry::getKey)
                                        .orElse("");
                                System.out.print(product);
        }

















        }
    }





}