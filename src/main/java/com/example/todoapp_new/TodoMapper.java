package com.example.todoapp_new;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TodoMapper {

    List<Todo> search(@Param("keyword") String keyword,
                      @Param("category") String category,
                      @Param("order") String order);

    int insert(Todo todo);

    Todo findById(@Param("id") Long id);

    int update(Todo todo);

    int deleteById(@Param("id") Long id);
}
