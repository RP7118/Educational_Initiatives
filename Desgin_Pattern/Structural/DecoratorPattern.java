package Structural;

import java.util.*;

// Component Interface
interface Query {
    String build();
}

// Concrete Component - Base Query
class BaseQuery implements Query {
    private String table;
    private String[] columns;
    
    public BaseQuery(String table, String... columns) {
        this.table = table;
        this.columns = columns.length > 0 ? columns : new String[]{"*"};
    }
    
    @Override
    public String build() {
        return "SELECT " + String.join(", ", columns) + " FROM " + table;
    }
}

// Abstract Decorator
abstract class QueryDecorator implements Query {
    protected Query wrappedQuery;
    
    public QueryDecorator(Query query) {
        this.wrappedQuery = query;
    }
    
    @Override
    public String build() {
        return wrappedQuery.build();
    }
}

// Concrete Decorator 1: Filter (WHERE clause)
class FilterDecorator extends QueryDecorator {
    private List<String> conditions = new ArrayList<>();
    
    public FilterDecorator(Query query) {
        super(query);
    }
    
    public FilterDecorator where(String column, String operator, Object value) {
        conditions.add(column + " " + operator + " '" + value + "'");
        return this;
    }
    
    public FilterDecorator and(String column, String operator, Object value) {
        return where(column, operator, value);
    }
    
    @Override
    public String build() {
        String baseQuery = wrappedQuery.build();
        if (conditions.isEmpty()) {
            return baseQuery;
        }
        return baseQuery + " WHERE " + String.join(" AND ", conditions);
    }
}

// Concrete Decorator 2: Sort (ORDER BY clause)
class SortDecorator extends QueryDecorator {
    private List<String> sortFields = new ArrayList<>();
    
    public SortDecorator(Query query) {
        super(query);
    }
    
    public SortDecorator orderBy(String column, String direction) {
        sortFields.add(column + " " + direction);
        return this;
    }
    
    @Override
    public String build() {
        String baseQuery = wrappedQuery.build();
        if (sortFields.isEmpty()) {
            return baseQuery;
        }
        return baseQuery + " ORDER BY " + String.join(", ", sortFields);
    }
}

// Concrete Decorator 3: Pagination (LIMIT OFFSET)
class PaginationDecorator extends QueryDecorator {
    private int limit;
    private int offset;
    
    public PaginationDecorator(Query query, int limit, int offset) {
        super(query);
        this.limit = limit;
        this.offset = offset;
    }
    
    @Override
    public String build() {
        return wrappedQuery.build() + " LIMIT " + limit + " OFFSET " + offset;
    }
}

// Concrete Decorator 4: Join
class JoinDecorator extends QueryDecorator {
    private String joinClause;
    
    public JoinDecorator(Query query, String joinType, String table, String condition) {
        super(query);
        this.joinClause = " " + joinType + " " + table + " ON " + condition;
    }
    
    @Override
    public String build() {
        String baseQuery = wrappedQuery.build();
        int fromIndex = baseQuery.indexOf(" FROM ") + 6;
        int whereIndex = baseQuery.indexOf(" WHERE");
        
        if (whereIndex == -1) whereIndex = baseQuery.length();
        
        // Find end of table name
        int tableEnd = fromIndex;
        while (tableEnd < whereIndex && !Character.isWhitespace(baseQuery.charAt(tableEnd))) {
            tableEnd++;
        }
        
        return baseQuery.substring(0, tableEnd) + joinClause + baseQuery.substring(tableEnd);
    }
}

// Demo Application
public class DecoratorPattern {
    public static void main(String[] args) {
        System.out.println(" DATABASE QUERY BUILDER - DECORATOR PATTERN\n");
        
        // Example 1: Simple query with filter
        System.out.println("Example 1: Basic Filter Query");
        System.out.println("-".repeat(50));
        Query query1 = new BaseQuery("users", "id", "name", "email");
        query1 = new FilterDecorator(query1)
            .where("age", ">", 18)
            .and("status", "=", "active");
        System.out.println(query1.build());
        System.out.println();
        
        
        System.out.println(" Demo Complete!");
        System.out.println("\n Benefits:");
        System.out.println(" Flexible query construction");
        System.out.println(" Reusable decorators");
        System.out.println(" Easy to extend");
        System.out.println(" Clean separation of concerns");
    }
}