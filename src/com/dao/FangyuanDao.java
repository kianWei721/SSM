package com.dao;

import com.pojo.Fangyuan;
import com.pojo.FangyuanQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FangyuanDao {
    int countByExample(FangyuanQuery example);

    int deleteByExample(FangyuanQuery example);

    int deleteByPrimaryKey(Integer fid);

    int insert(Fangyuan record);

    int insertSelective(Fangyuan record);

    List<Fangyuan> selectByExample(FangyuanQuery example);

    Fangyuan selectByPrimaryKey(Integer fid);

    int updateByExampleSelective(@Param("record") Fangyuan record, @Param("example") FangyuanQuery example);

    int updateByExample(@Param("record") Fangyuan record, @Param("example") FangyuanQuery example);

    int updateByPrimaryKeySelective(Fangyuan record);

    int updateByPrimaryKey(Fangyuan record);

    @org.apache.ibatis.annotations.Select("SELECT fid FROM fangyuan WHERE fid = #{fid} FOR UPDATE")
    Integer lockById(@Param("fid") Integer fid);

    @org.apache.ibatis.annotations.Update("UPDATE fangyuan SET status = #{next} WHERE fid = #{fid} AND status = #{expected}")
    int transition(@Param("fid") Integer fid, @Param("expected") String expected, @Param("next") String next);

    @org.apache.ibatis.annotations.Update("UPDATE fangyuan SET xujiacount = COALESCE(xujiacount, 0) + 1 WHERE fid = #{fid} AND status = '未成交'")
    int report(@Param("fid") Integer fid);
}