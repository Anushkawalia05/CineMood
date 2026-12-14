package cinemood.service;

import java.sql.SQLException;
import java.util.List;

/** Generic CRUD contract implemented by the JDBC movie repository. */
public interface CrudRepository<T, ID> {
    List<T> findAll(String search) throws SQLException;
    T findById(ID id) throws SQLException;
    ID create(String title,int year,int runtime,double rating,String synopsis) throws SQLException;
    boolean update(ID id,String title,int year,int runtime,double rating,String synopsis) throws SQLException;
    boolean delete(ID id) throws SQLException;
}
