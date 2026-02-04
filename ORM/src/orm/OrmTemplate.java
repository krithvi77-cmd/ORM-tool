package orm;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class OrmTemplate<T, ID> {

    private final Connection connection;

    public OrmTemplate(Connection connection) {
        this.connection = connection;
    }

    public void save(T entity) {
        try {
            Class<?> clazz = entity.getClass();
            String tableName = resolveTableName(clazz);
            
            StringJoiner colNames = new StringJoiner(", ");
            StringJoiner placeHolders = new StringJoiner(", ");
            List<Object> values = new ArrayList<>();

            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                Object val = field.get(entity);
                
                colNames.add(resolveColumnName(field));
                placeHolders.add("?");
                values.add(val);
            }

            String query = "INSERT INTO " + tableName + " (" + colNames + ") VALUES (" + placeHolders + ")";
            
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                for (int i = 0; i < values.size(); i++) {
                    ps.setObject(i + 1, values.get(i));
                }
                ps.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public T findById(Class<T> clazz, ID id) {
        try {
            String tableName = resolveTableName(clazz);
            Field idField = findIdField(clazz);
            String idCol = resolveColumnName(idField);

            String query = "SELECT * FROM " + tableName + " WHERE " + idCol + " = ?";
            
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                ps.setObject(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        T obj = clazz.getDeclaredConstructor().newInstance();
                        for (Field field : clazz.getDeclaredFields()) {
                            field.setAccessible(true);
                            String colName = resolveColumnName(field);
                            Object colVal = rs.getObject(colName);
                            field.set(obj, colVal);
                        }
                        return obj;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deleteById(Class<T> clazz, ID id) {
        try {
            String tableName = resolveTableName(clazz);
            Field idField = findIdField(clazz);
            String idCol = resolveColumnName(idField);

            String query = "DELETE FROM " + tableName + " WHERE " + idCol + " = ?";
            
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                ps.setObject(1, id);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String resolveTableName(Class<?> clazz) {
        if (clazz.isAnnotationPresent(Entity.class)) {
            Entity e = clazz.getAnnotation(Entity.class);
            if (!e.value().isEmpty()) return e.value();
        }
        return clazz.getSimpleName();
    }

    private String resolveColumnName(Field field) {
        if (field.isAnnotationPresent(Column.class)) {
            Column c = field.getAnnotation(Column.class);
            if (!c.value().isEmpty()) return c.value();
        }
        return field.getName();
    }

    private Field findIdField(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(Id.class)) return f;
        }
        throw new RuntimeException("Entity is missing @Id annotation");
    }
}
