package com.controller;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.dao.FangyuanDao;
import com.dao.MyuserDao;
import com.dao.YuyueDao;
import com.pojo.Fangyuan;
import com.pojo.FangyuanQuery;
import com.pojo.FangyuanQuery.Criteria;
import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.pojo.Yuyue;
import com.pojo.YuyueQuery;

import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class YuYueController {
    @Autowired private com.service.EstateService estate;

    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }

    @Autowired
	private MyuserDao  md;
    
    @Autowired
    private FangyuanDao fd;
	
    @Autowired
	private YuyueDao  yd; 
    
@org.springframework.web.bind.annotation.PostMapping("yuyueadd.do")
    public String addfrontYuyue(Yuyue input, HttpServletRequest request) {
        estate.requestAppointment(actor(request), input.getFid(), input.getTel(), input.getYmessage());
        return "redirect:toshowFangyuan.do?fid=" + input.getFid();
    }

    @RequestMapping("showmyyuyue.do")
		public  String  showmyyuyue( Yuyue   yuyue  ,HttpServletRequest request){
	    	YuyueQuery  mq=new YuyueQuery();
	    	Myuser user=  (Myuser)request.getSession().getAttribute("dangqianyonghu");
			    if(user==null){
			    	 request.setAttribute("message", "<script>alert('请先登录')</script>");
			    	 return "login.jsp";
			    }
			    mq.createCriteria().andUidEqualTo(user.getUid());//查自己的预约信息
			 List<Yuyue> list=  yd.selectByExample(mq); 
			 request.setAttribute("list", list); 
			
			return "yuyuefrontList.jsp";
		} 
    
    
    /////////////////////后端处理/////////////////////////////////////////////////////////////////   
    
    
    
    
    @RequestMapping("back/showYuyue.do")
	public  String  showYuyue( Yuyue   yuyue  ,HttpServletRequest request){
    	YuyueQuery  mq=new YuyueQuery();
		    if(yuyue!=null&&yuyue.getCreatetime()!=null&&!"".equals(yuyue.getCreatetime())){
		    	mq.createCriteria().andCreatetimeGreaterThan(yuyue.getCreatetime());
		    }
		     
		    
		    mq.setPageNo(yuyue.getCurrentPage());
		    mq.setPageSize(yuyue.getSize());
		    
		    int count =yd.countByExample(mq); //查询记录数
		    yuyue.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Yuyue> list=  yd.selectByExample(mq);
		 request.setAttribute("pager",yuyue); 
		 request.setAttribute("list", list); 
		
		return "yuyueList.jsp";
	}
	
    
    @RequestMapping("back/showMyYuyue.do")//查询当前经纪人的所有预约
   	public  String  showMyYuyue( Yuyue   yuyue  ,HttpServletRequest request){
    	Myuser user=  (Myuser)request.getSession().getAttribute("dangqianyonghu");
	    if(user==null){
	    	 request.setAttribute("message", "<script>alert('请先登录')</script>");
	    	 return "login.jsp";
	    }
    	//查询当前经纪人的  所有房源   且状态不是已成交
    	 FangyuanQuery fq=new FangyuanQuery();
    	  Criteria  fc=  fq.createCriteria();
    	      fc.andFaburenidEqualTo(user.getUid()).andStatusNotEqualTo("已成交");
    	      fq.or().andWeituorenidEqualTo(user.getUid());
    	 
    	  List<Fangyuan> flist=    fd.selectByExample(fq);
    	      
    	      
       	YuyueQuery  mq=new YuyueQuery();
       com.pojo.YuyueQuery.Criteria c=	mq.createCriteria();
   		    if(yuyue!=null&&yuyue.getCreatetime()!=null&&!"".equals(yuyue.getCreatetime())){
   		    	c.andCreatetimeGreaterThan(yuyue.getCreatetime());
   		    }
   		      List<Integer> ilist=new ArrayList<>();
   		      
   		     for(Fangyuan f:flist){
   		    	 ilist.add(f.getFid());
   		     }
   		  if (ilist.isEmpty()) {
            yuyue.setTotalCount(0);
            request.setAttribute("pager", yuyue);
            request.setAttribute("list", java.util.List.of());
            return "yuyuemyList.jsp";
        }
        c.andFidIn(ilist);
   		    
   		    mq.setPageNo(yuyue.getCurrentPage());
   		    mq.setPageSize(yuyue.getSize());
   		    
   		    int count =yd.countByExample(mq); //查询记录数
   		    yuyue.setTotalCount(count); //设置查询出来的总记录条数
   		    
   		 List<Yuyue> list=  yd.selectByExample(mq);
   		 request.setAttribute("pager",yuyue); 
   		 request.setAttribute("list", list); 
   		
   		return "yuyuemyList.jsp";
   	}
    
    
 
		@org.springframework.web.bind.annotation.PostMapping(value="back/addYuyue.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> addYuyue(Yuyue input, HttpServletRequest request) {
        estate.requestAppointment(actor(request), input.getFid(), input.getTel(), input.getYmessage());
        return Map.of("success","success","msg","预约已提交");
    }

    @org.springframework.web.bind.annotation.PostMapping(value="back/delYuyue.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> delYuyue(Integer[] ids, HttpServletRequest request) {
        estate.cancelAll(actor(request), ids);
        return Map.of("success","success","msg","预约已取消");
    }

    @RequestMapping("back/toupdateYuyue.do")
   	  public String  showOneYuyue(Integer yid,HttpServletRequest  request){
			Yuyue g = estate.appointment(actor(request), yid);
		   		     request.setAttribute("g", g);  
		   		     return "yuyueUpdate.jsp"; 
		}
		
		@org.springframework.web.bind.annotation.PostMapping(value="back/updateYuyue.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> updateYuyue(Yuyue input, HttpServletRequest request) {
        com.domain.AppointmentStatus next;
        try { next = com.domain.AppointmentStatus.from(input.getStatus()); }
        catch (IllegalArgumentException e) { throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST); }
        estate.decide(actor(request), input.getYid(), next, input.getReceive());
        return Map.of("success","success","msg","操作成功");
    }

    @InitBinder
		public void init(WebDataBinder binder) {
		binder.registerCustomEditor(Date.class, new CustomDateEditor(new SimpleDateFormat("yyyy-MM-dd"), true));
		}    	
    	 
    
    
	
	
}
