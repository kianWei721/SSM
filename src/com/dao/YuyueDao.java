package com.dao;

import com.pojo.Yuyue;
import com.pojo.YuyueQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface YuyueDao {
    int countByExample(YuyueQuery example);

    int deleteByExample(YuyueQuery example);

    int deleteByPrimaryKey(Integer yid);

    int insert(Yuyue record);

    int insertSelective(Yuyue record);

    List<Yuyue> selectByExample(YuyueQuery example);

    Yuyue selectByPrimaryKey(Integer yid);

    int updateByExampleSelective(@Param("record") Yuyue record, @Param("example") YuyueQuery example);

    int updateByExample(@Param("record") Yuyue record, @Param("example") YuyueQuery example);

    int updateByPrimaryKeySelective(Yuyue record);

    int updateByPrimaryKey(Yuyue record);

    @org.apache.ibatis.annotations.Select("SELECT y.* FROM yuyue y JOIN fangyuan f ON y.fid = f.fid WHERE (#{admin} = TRUE OR f.faburenid = #{uid} OR f.weituorenid = #{uid}) ORDER BY y.yid DESC LIMIT 100")
    @org.apache.ibatis.annotations.ResultMap("BaseResultMap")
    List<Yuyue> selectManaged(@Param("uid") Integer uid, @Param("admin") boolean admin);

    @org.apache.ibatis.annotations.Update("UPDATE yuyue SET status = #{next}, receive = #{reply}, receivetime = CURRENT_TIMESTAMP WHERE yid = #{id} AND (status = '申请' OR status IS NULL)")
    int decide(@Param("id") Integer id, @Param("next") String next, @Param("reply") String reply);
}