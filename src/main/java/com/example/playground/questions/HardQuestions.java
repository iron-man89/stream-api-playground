package com.example.playground.questions;

import com.example.playground.model.*;
import com.example.playground.util.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.*;
import java.time.*;

public class HardQuestions {
    public static void run() {
        DataStore ds = DataLoader.load();
        List<Person> persons = ds.getPersons();
        List<Product> products = ds.getProducts();
        List<Order> orders = ds.getOrders();
        List<Department> depts = ds.getDepartments();

        h01_nestedGroupingAvg(products);
        h02_highestSpender(persons, orders);
        h03_deptWithMostEmployees(persons, depts);
        h04_partitionOrdersByHighValue(orders);
        h05_joinPersonsWithDept(persons, depts);
        h06_topSpendersTop3(orders, persons);
        h07_productsNeverOrdered(products, orders);
        h08_personSpentPerCategory(orders, products, persons);
        h09_runningRevenueByDate(orders);
        h10_kMostRecentOrders(orders, 5);
        h11_histogramAges(persons);
        h12_longestName(persons);
        h13_wordFrequencyFromNames(persons);
        h14_pairwiseCombinationsOfProducts(products);
        h15_duplicateFirstCharNames(persons);
        h16_groupOrdersByMonth(orders);
        h17_cartValueStats(orders);
        h18_topCategoryByAvgPrice(products);
        h19_commonProductsBetweenBuyers(orders, 1, 7);
        h20_sortPersonsByDeptThenAge(persons, depts);
    }

    /** H1: category -> average price */
    static void h01_nestedGroupingAvg(List<Product> products) {
        Map<String, Double> map = products.stream().collect(Collectors.groupingBy(Product::getCategory, Collectors.averagingDouble(Product::getPrice)));
        QUtil.printMap("H1 Avg price per category", map);
    }

    /** H2: Highest spender person by totalAmount */
    static void h02_highestSpender(List<Person> persons, List<Order> orders) {
        Map<Integer, Double> spent = orders.stream().collect(Collectors.groupingBy(Order::getPersonId, Collectors.summingDouble(Order::getTotalAmount)));
        var entry = spent.entrySet().stream().max(Map.Entry.comparingByValue());
        String name = entry.map(e -> persons.stream().filter(p -> p.getId()==e.getKey()).findFirst().map(Person::getName).orElse("?"))
                           .orElse("-"); 
        QUtil.print("H2 Highest spender", name);
    }

    /** H3: Department with most employees -> name */
    static void h03_deptWithMostEmployees(List<Person> persons, List<Department> depts) {
        Map<Integer, Long> counts = persons.stream().collect(Collectors.groupingBy(Person::getDepartmentId, Collectors.counting()));
        int deptId = counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(-1);
        String deptName = depts.stream().filter(d -> d.getId()==deptId).map(Department::getName).findFirst().orElse("-");
        QUtil.print("H3 Dept with most employees", deptName);
    }

    /** H4: Partition orders by high value (> 50k) */
    static void h04_partitionOrdersByHighValue(List<Order> orders) {
        Map<Boolean, List<Integer>> map = orders.stream().collect(Collectors.partitioningBy(o -> o.getTotalAmount() > 50000, Collectors.mapping(Order::getId, Collectors.toList())));
        QUtil.printMap("H4 High value partitions", map);
    }

    /** H5: Join persons with department name -> personName:deptName */
    static void h05_joinPersonsWithDept(List<Person> persons, List<Department> depts) {
        Map<Integer, String> deptNames = depts.stream().collect(Collectors.toMap(Department::getId, Department::getName));
        Map<String, String> res = persons.stream().collect(Collectors.toMap(Person::getName, p -> deptNames.get(p.getDepartmentId())));
        QUtil.printMap("H5 Person->Dept", res);
    }

    /** H6: Top 3 spenders names */
    static void h06_topSpendersTop3(List<Order> orders, List<Person> persons) {
        Map<Integer, Double> spent = orders.stream().collect(Collectors.groupingBy(Order::getPersonId, Collectors.summingDouble(Order::getTotalAmount)));
        Map<Integer, String> idToName = persons.stream().collect(Collectors.toMap(Person::getId, Person::getName));
        List<String> top3 = spent.entrySet().stream().sorted(Map.Entry.<Integer,Double>comparingByValue().reversed()).limit(3).map(e -> idToName.get(e.getKey())).toList();
        QUtil.printList("H6 Top3 spenders", top3);
    }

    /** H7: Products never ordered -> names */
    static void h07_productsNeverOrdered(List<Product> products, List<Order> orders) {
        Set<Integer> ordered = orders.stream().flatMap(o -> o.getProductIds().stream()).collect(Collectors.toSet());
        List<String> never = products.stream().filter(p -> !ordered.contains(p.getId())).map(Product::getName).sorted().toList();
        QUtil.printList("H7 Never ordered", never);
    }

    /** H8: For each person, total spent per category */
    static void h08_personSpentPerCategory(List<Order> orders, List<Product> products, List<Person> persons) {
        Map<Integer, String> productToCat = products.stream().collect(Collectors.toMap(Product::getId, Product::getCategory));
        Map<Integer, String> personToName = persons.stream().collect(Collectors.toMap(Person::getId, Person::getName));

        Map<String, Map<String, Double>> result =
            orders.stream().flatMap(o -> o.getProductIds().stream().map(pid -> Map.entry(o.getPersonId(), productToCat.get(pid))))
            .collect(Collectors.groupingBy(e -> personToName.get(e.getKey()),
                     Collectors.groupingBy(Map.Entry::getValue, Collectors.counting())))
            .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                    e -> e.getValue().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, v -> v.getValue().doubleValue()))));

        QUtil.printMap("H8 Person->CategoryCounts", result);
    }

    /** H9: Running cumulative revenue by date (sorted) */
    static void h09_runningRevenueByDate(List<Order> orders) {
        Map<LocalDate, Double> byDate = orders.stream().collect(Collectors.groupingBy(Order::getOrderDate, Collectors.summingDouble(Order::getTotalAmount)));
        List<LocalDate> dates = byDate.keySet().stream().sorted().toList();
        double sum = 0.0;
        Map<LocalDate, Double> running = new LinkedHashMap<>();
        for (LocalDate d: dates) {
            sum += byDate.get(d);
            running.put(d, sum);
        }
        QUtil.printMap("H9 Running revenue", running);
    }

    /** H10: k most recent orders -> ids */
    static void h10_kMostRecentOrders(List<Order> orders, int k) {
        List<Integer> ids = orders.stream().sorted(Comparator.comparing(Order::getOrderDate).reversed()).limit(k).map(Order::getId).toList();
        QUtil.printList("H10 Most recent " + k, ids);
    }

    /** H11: Age histogram buckets: [<=25, 26-35, 36-45, >45] */
    static void h11_histogramAges(List<Person> persons) {
        Map<String, Long> map = persons.stream().collect(Collectors.groupingBy(p -> {
            int a = p.getAge();
            if (a <= 25) return "<=25";
            if (a <= 35) return "26-35";
            if (a <= 45) return "36-45";
            return ">45";
        }, Collectors.counting()));
        QUtil.printMap("H11 Age histogram", map);
    }

    /** H12: Longest name */
    static void h12_longestName(List<Person> persons) {
        String name = persons.stream().map(Person::getName).max(Comparator.comparingInt(String::length)).orElse("-");
        QUtil.print("H12 Longest name", name);
    }

    /** H13: Word frequency (split names into letters) */
    static void h13_wordFrequencyFromNames(List<Person> persons) {
        Map<Character, Long> freq = persons.stream().map(Person::getName)
            .flatMap(s -> s.chars().mapToObj(c -> Character.toLowerCase((char)c)))
            .filter(Character::isLetter)
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        QUtil.printMap("H13 Letter frequency", freq);
    }

    /** H14: All unique pair combinations of products (ids) count */
    static void h14_pairwiseCombinationsOfProducts(List<Product> products) {
        List<Integer> ids = products.stream().map(Product::getId).toList();
        long pairs = 0;
        for (int i=0;i<ids.size();i++) for (int j=i+1;j<ids.size();j++) pairs++;
        QUtil.print("H14 Unique product pairs", pairs);
    }

    /** H15: Names that start with same first char appears more than once -> char->names */
    static void h15_duplicateFirstCharNames(List<Person> persons) {
        Map<Character, List<String>> map = persons.stream().collect(Collectors.groupingBy(p -> Character.toUpperCase(p.getName().charAt(0)), Collectors.mapping(Person::getName, Collectors.toList())));
        Map<Character, List<String>> filtered = map.entrySet().stream().filter(e -> e.getValue().size() > 1).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        QUtil.printMap("H15 Duplicated initials", filtered);
    }

    /** H16: Group orders by Year-Month -> order count */
    static void h16_groupOrdersByMonth(List<Order> orders) {
        Map<String, Long> map = orders.stream().collect(Collectors.groupingBy(o -> o.getOrderDate().getYear()+"-"+String.format("%02d", o.getOrderDate().getMonthValue()), Collectors.counting()));
        QUtil.printMap("H16 Orders per month", map);
    }

    /** H17: Double summary stats for order totals */
    static void h17_cartValueStats(List<Order> orders) {
        DoubleSummaryStatistics stats = orders.stream().collect(Collectors.summarizingDouble(Order::getTotalAmount));
        QUtil.print("H17 Stats", stats);
    }

    /** H18: Category with highest average price */
    static void h18_topCategoryByAvgPrice(List<Product> products) {
        String cat = products.stream().collect(Collectors.groupingBy(Product::getCategory, Collectors.averagingDouble(Product::getPrice)))
            .entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("-");
        QUtil.print("H18 Top category by avg price", cat);
    }

    /** H19: Common products between two buyers (by personId) */
    static void h19_commonProductsBetweenBuyers(List<Order> orders, int p1, int p2) {
        Set<Integer> s1 = orders.stream().filter(o -> o.getPersonId()==p1).flatMap(o -> o.getProductIds().stream()).collect(Collectors.toSet());
        Set<Integer> s2 = orders.stream().filter(o -> o.getPersonId()==p2).flatMap(o -> o.getProductIds().stream()).collect(Collectors.toSet());
        s1.retainAll(s2);
        QUtil.printList("H19 Common products of " + p1 + " & " + p2, s1.stream().sorted().toList());
    }

    /** H20: Sort persons by dept name asc then age desc -> names */
    static void h20_sortPersonsByDeptThenAge(List<Person> persons, List<Department> depts) {
        Map<Integer, String> deptName = depts.stream().collect(Collectors.toMap(Department::getId, Department::getName));
        List<String> list = persons.stream()
            .sorted(Comparator.comparing((Person p) -> deptName.get(p.getDepartmentId()))
                    .thenComparing(Comparator.comparingInt(Person::getAge).reversed()))
            .map(Person::getName).toList();
        QUtil.printList("H20 Dept then age", list);
    }
}
