package com.controller;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.dao.MyuserDao;
import com.dao.PinglunDao;
import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.pojo.Pinglun;
import com.pojo.PinglunQuery;

import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class PinglunController {
    @Autowired private com.service.ResourceHubService hub;
    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }
    @Autowired
	private PinglunDao  pd; 
    
    
    
	@org.springframework.web.bind.annotation.PostMapping("addfrontpinglun.do")
    public String addfrontPinglun(Pinglun input, HttpServletRequest request) {
        hub.comment(actor(request), input.getFid(), input.getContent());
        return "redirect:toshowFangyuan.do?fid=" + input.getFid();
    }

    @RequestMapping("back/showPinglun.do")
	public  String  showEmployee( Pinglun   pinglun  ,HttpServletRequest request){
    	PinglunQuery  mq=new PinglunQuery();
		    if(pinglun!=null&&pinglun.getContent()!=null&&!"".equals(pinglun.getContent())){
		    	mq.createCriteria().andContentLike("%"+pinglun.getContent()+"%");
		    }
		    
		    mq.setPageNo(pinglun.getCurrentPage());
		    mq.setPageSize(pinglun.getSize());
		    
		    int count =pd.countByExample(mq); //查询记录数
		    pinglun.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Pinglun> list=  pd.selectByExample(mq);
		 request.setAttribute("pager",pinglun); 
		 request.setAttribute("list", list); 
		
		return "pinglunList.jsp";
	}
	
 
		@org.springframework.web.bind.annotation.PostMapping(value="back/addPinglun.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> addPinglun(Pinglun input, HttpServletRequest request) {
        hub.comment(actor(request), input.getFid(), input.getContent());
        return Map.of("success","success","msg","操作成功");
    }

    @RequestMapping(value="back/delPinglun.do",produces="application/json") //删除信息
		@ResponseBody
   public Map<String, Object>  delPinglun(Integer[]  ids ,HttpServletRequest  request){

			String msg="操作成功";
			if(ids!=null&&ids.length>0){
			try{
				PinglunQuery gq=new PinglunQuery();
				   gq.createCriteria().andPidIn(Arrays.asList(ids));
				   pd.deleteByExample(gq);  
			}catch(Exception e){
				msg="数据存在依赖关系不能删除请删除新增加的信息";
			}
			}
			
			Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", msg); 

			  return json;
   }
		@RequestMapping("back/toupdatePinglun.do")
   	  public String  showOnePinglun(Integer pid,HttpServletRequest  request){
			Pinglun g=    pd.selectByPrimaryKey(pid);
		   		     request.setAttribute("g", g);  
		   		     return "pinglunUpdate.jsp"; 
		}
		
		
			@RequestMapping("back/tohuifuPinglun.do")
	   	  public String  tohuifuPinglun(Integer pid,HttpServletRequest  request){
				Pinglun g=    pd.selectByPrimaryKey(pid);
			   		     request.setAttribute("g", g);  
			   		     return "pinglunHuifu.jsp"; 
			}
		
		
		
		
		@RequestMapping(value="back/updatePinglun.do",produces="application/json")
		@ResponseBody
		public Map<String, Object>  updatePinglun(Pinglun  pinglun,HttpServletRequest request){ 
			
			PinglunQuery cq=new PinglunQuery();
			    cq.createCriteria().andPidEqualTo(pinglun.getPid());
			  int result=   pd.updateByExampleSelective(pinglun, cq);

	        //  return "redirect:showPinglun.do";
	          
	          
	        
	          //将要被返回到客户端的对象
	          Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", "操作成功"); 

			  return json;
		}
	 
		
 
    
    
    
	
	
}
