package com.example.playground.questions;

import com.example.playground.model.*;
import com.example.playground.util.*;

import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.*;

public class MediumQuestions {
    public static void run() {
        DataStore ds = DataLoader.load();
        List<Person> persons = ds.getPersons();
        List<Product> products = ds.getProducts();
        List<Order> orders = ds.getOrders();
        List<Department> depts = ds.getDepartments();

        q01_groupPersonsByDept(persons);
        q02_avgAgeByGender(persons);
        q03_top3ExpensiveProducts(products);
        q04_flattenAllProductIds(orders);
        q05_ordersInLast60Days(orders);
        q06_distinctBuyers(orders, persons);
        q07_sumByCategory(products);
        q08_mapPersonIdToName(persons);
        q09_oldestPerson(persons);
        q10_namesJoined(persons);
        q11_productsSortedMulti(products);
        q12_partitionAgeAbove40(persons);
        q13_productNameToPriceMap(products);
        q14_totalItemsOrdered(orders);
        q15_firstOrderDate(persons, orders);
        q16_ordersByPersonId(orders);
        q17_mostExpensivePerCategory(products);
        q18_categorySet(products);
        q19_countPersonsPerLocation(persons, depts);
        q20_distinctOrderDates(orders);
    }

    /** Group persons by departmentId -> count */
    static void q01_groupPersonsByDept(List<Person> persons) {
        Map<Integer, Long> map = persons.stream().collect(Collectors.groupingBy(Person::getDepartmentId, Collectors.counting()));
        QUtil.printMap("M1 Persons per deptId", map);
    }

    /** Average age by gender */
    static void q02_avgAgeByGender(List<Person> persons) {
        Map<String, Double> map = persons.stream().collect(Collectors.groupingBy(Person::getGender, Collectors.averagingInt(Person::getAge)));
        QUtil.printMap("M2 Avg age by gender", map);
    }

    /** Top 3 expensive products names */
    static void q03_top3ExpensiveProducts(List<Product> products) {
        List<String> top3 = products.stream().sorted(Comparator.comparingDouble(Product::getPrice).reversed()).limit(3).map(Product::getName).toList();
        QUtil.printList("M3 Top3 pricey", top3);
    }

    /** Flatten all productIds from all orders -> distinct sorted */
    static void q04_flattenAllProductIds(List<Order> orders) {
        List<Integer> ids = orders.stream().flatMap(o -> o.getProductIds().stream()).distinct().sorted().toList();
        QUtil.printList("M4 All productIds", ids);
    }

    /** Orders in last 60 days from today (relative to LocalDate.now()) */
    static void q05_ordersInLast60Days(List<Order> orders) {
        LocalDate cutoff = LocalDate.now().minusDays(60);
        List<Integer> recent = orders.stream().filter(o -> !o.getOrderDate().isBefore(cutoff)).map(Order::getId).sorted().toList();
        QUtil.printList("M5 Orders last 60d", recent);
    }

    /** Distinct buyers (person names) */
    static void q06_distinctBuyers(List<Order> orders, List<Person> persons) {
        Set<Integer> buyerIds = orders.stream().map(Order::getPersonId).collect(Collectors.toSet());
        Map<Integer, String> idToName = persons.stream().collect(Collectors.toMap(Person::getId, Person::getName));
        List<String> names = buyerIds.stream().map(idToName::get).sorted().toList();
        QUtil.printList("M6 Buyers", names);
    }

    /** Sum of prices per category */
    static void q07_sumByCategory(List<Product> products) {
        Map<String, Double> map = products.stream().collect(Collectors.groupingBy(Product::getCategory, Collectors.summingDouble(Product::getPrice)));
        QUtil.printMap("M7 Sum price by category", map);
    }

    /** Map personId -> name */
    static void q08_mapPersonIdToName(List<Person> persons) {
        Map<Integer, String> map = persons.stream().collect(Collectors.toMap(Person::getId, Person::getName));
        QUtil.printMap("M8 personId->name", map);
    }

    /** Oldest person name */
    static void q09_oldestPerson(List<Person> persons) {
        String name = persons.stream().max(Comparator.comparingInt(Person::getAge)).map(Person::getName).orElse("-");
        QUtil.print("M9 Oldest person", name);
    }

    /** Join all names with comma */
    static void q10_namesJoined(List<Person> persons) {
        String s = persons.stream().map(Person::getName).collect(Collectors.joining(", "));
        QUtil.print("M10 Names joined", s);
    }

    /** Sort products by category asc then price desc -> names */
    static void q11_productsSortedMulti(List<Product> products) {
        List<String> list = products.stream()
            .sorted(Comparator.comparing(Product::getCategory).thenComparing(Comparator.comparingDouble(Product::getPrice).reversed()))
            .map(Product::getName).toList();
        QUtil.printList("M11 Multi sort", list);
    }

    /** Partition persons by age > 40 -> names */
    static void q12_partitionAgeAbove40(List<Person> persons) {
        Map<Boolean, List<String>> map = persons.stream().collect(Collectors.partitioningBy(p -> p.getAge() > 40, Collectors.mapping(Person::getName, Collectors.toList())));
        QUtil.printMap("M12 Partition >40", map);
    }

    /** Map product name -> price */
    static void q13_productNameToPriceMap(List<Product> products) {
        Map<String, Double> map = products.stream().collect(Collectors.toMap(Product::getName, Product::getPrice));
        QUtil.printMap("M13 name->price", map);
    }

    /** Total number of items ordered (sum of productIds sizes) */
    static void q14_totalItemsOrdered(List<Order> orders) {
        int total = orders.stream().mapToInt(o -> o.getProductIds().size()).sum();
        QUtil.print("M14 Total items ordered", total);
    }

    /** First order date for each person (min order date) */
    static void q15_firstOrderDate(List<Person> persons, List<Order> orders) {
        Map<Integer, LocalDate> first = orders.stream().collect(Collectors.groupingBy(Order::getPersonId, Collectors.mapping(Order::getOrderDate, Collectors.collectingAndThen(Collectors.minBy(LocalDate::compareTo), opt -> opt.orElse(null)))));
        Map<String, LocalDate> nameToDate = persons.stream().collect(Collectors.toMap(Person::getName, p -> first.get(p.getId())));
        QUtil.printMap("M15 First order date by name", nameToDate);
    }

    /** Orders grouped by personId -> orderIds */
    static void q16_ordersByPersonId(List<Order> orders) {
        Map<Integer, List<Integer>> map = orders.stream().collect(Collectors.groupingBy(Order::getPersonId, Collectors.mapping(Order::getId, Collectors.toList())));
        QUtil.printMap("M16 Orders by personId", map);
    }

    /** Most expensive product per category -> name */
    static void q17_mostExpensivePerCategory(List<Product> products) {
        Map<String, String> map = products.stream().collect(Collectors.groupingBy(Product::getCategory,
            Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparingDouble(Product::getPrice)),
                opt -> opt.map(Product::getName).orElse(null))));
        QUtil.printMap("M17 Max per category", map);
    }

    /** Category -> set of product names */
    static void q18_categorySet(List<Product> products) {
        Map<String, Set<String>> map = products.stream().collect(Collectors.groupingBy(Product::getCategory, Collectors.mapping(Product::getName, Collectors.toSet())));
        QUtil.printMap("M18 Category->names", map);
    }

    /** Count persons per location (via department mapping) */
    static void q19_countPersonsPerLocation(List<Person> persons, List<Department> depts) {
        Map<Integer, String> deptToLoc = depts.stream().collect(Collectors.toMap(Department::getId, Department::getLocation));
        Map<String, Long> map = persons.stream().collect(Collectors.groupingBy(p -> deptToLoc.get(p.getDepartmentId()), Collectors.counting()));
        QUtil.printMap("M19 Persons per location", map);
    }

    /** Distinct order dates sorted */
    static void q20_distinctOrderDates(List<Order> orders) {
        List<LocalDate> dates = orders.stream().map(Order::getOrderDate).distinct().sorted().toList();
        QUtil.printList("M20 Distinct dates", dates);
    }
}
