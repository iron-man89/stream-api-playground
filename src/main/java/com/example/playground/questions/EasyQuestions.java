package com.example.playground.questions;

import com.example.playground.model.*;
import com.example.playground.util.*;

import java.util.*;
import java.util.stream.*;

public class EasyQuestions {
    public static void run() {
        DataStore ds = DataLoader.load();
        List<Person> persons = ds.getPersons();
        List<Product> products = ds.getProducts();
        List<Order> orders = ds.getOrders();
        List<Department> depts = ds.getDepartments();

        q01_names(persons);
        q02_countOlderThan30(persons);
        q03_minMaxProductPrice(products);
        q04_sortPersonsByAge(persons);
        q05_distinctCategories(products);
        q06_top2ExpensiveProducts(products);
        q07_anyMatchHR(persons);
        q08_firstTwoNamesSorted(persons);
        q09_totalRevenue(orders);
        q10_productsCountByCategory(products);
    }

    /** Q1: Get names of all persons
     * Expected (default data): [Alice, Bob, Charlie, Diana, Esha, Farhan, Gopal, Hina, Ian, Jaya, Kunal, Leela]
     */
    static void q01_names(List<Person> persons) {
        List<String> names = persons.stream().map(Person::getName).toList();
        QUtil.printList("Q1 Names", names);
    }

    /** Q2: Count persons older than 30
     * Expected (default data): 7
     */
    static void q02_countOlderThan30(List<Person> persons) {
        long count = persons.stream().filter(p -> p.getAge() > 30).count();
        QUtil.print("Q2 Count >30", count);
    }

    /** Q3: Min/Max product price names (by price) */
    static void q03_minMaxProductPrice(List<Product> products) {
        var min = products.stream().min(Comparator.comparingDouble(Product::getPrice)).map(Product::getName).orElse("-");
        var max = products.stream().max(Comparator.comparingDouble(Product::getPrice)).map(Product::getName).orElse("-");
        QUtil.print("Q3 Min price product", min);
        QUtil.print("Q3 Max price product", max);
    }

    /** Q4: Sort persons by age ascending -> names */
    static void q04_sortPersonsByAge(List<Person> persons) {
        List<String> names = persons.stream().sorted(Comparator.comparingInt(Person::getAge)).map(Person::getName).toList();
        QUtil.printList("Q4 Sorted by age", names);
    }

    /** Q5: Distinct product categories */
    static void q05_distinctCategories(List<Product> products) {
        List<String> cats = products.stream().map(Product::getCategory).distinct().sorted().toList();
        QUtil.printList("Q5 Categories", cats);
    }

    /** Q6: Top 2 expensive product names */
    static void q06_top2ExpensiveProducts(List<Product> products) {
        List<String> top2 = products.stream().sorted(Comparator.comparingDouble(Product::getPrice).reversed()).limit(2).map(Product::getName).toList();
        QUtil.printList("Q6 Top2 pricey", top2);
    }

    /** Q7: Any person in HR? */
    static void q07_anyMatchHR(List<Person> persons) {
        boolean any = persons.stream().anyMatch(p -> p.getDepartmentId() == 3);
        QUtil.print("Q7 Any HR", any);
    }

    /** Q8: First two names alphabetically */
    static void q08_firstTwoNamesSorted(List<Person> persons) {
        List<String> firstTwo = persons.stream().map(Person::getName).sorted().limit(2).toList();
        QUtil.printList("Q8 First two names", firstTwo);
    }

    /** Q9: Sum total revenue across orders */
    static void q09_totalRevenue(List<Order> orders) {
        double sum = orders.stream().mapToDouble(Order::getTotalAmount).sum();
        QUtil.print("Q9 Total revenue", sum);
    }

    /** Q10: Count of products by category */
    static void q10_productsCountByCategory(List<Product> products) {
        Map<String, Long> map = products.stream().collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
        QUtil.printMap("Q10 Products per category", map);
    }
}
