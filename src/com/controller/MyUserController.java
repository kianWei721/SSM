package com.controller;

import com.service.FileStorage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.dao.MyuserDao;
import com.security.AccountAccess;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus; 
import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.pojo.MyuserQuery.Criteria;

import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class MyUserController {
    @Autowired
    private FileStorage storage;

    @Autowired
	private MyuserDao md;

    @ResponseStatus(HttpStatus.FORBIDDEN)
    private static class AccessDenied extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private Myuser currentUser(HttpServletRequest request) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }

    private void requireOwner(HttpServletRequest request, Integer uid) {
        if (!AccountAccess.isOwner(currentUser(request), uid)) {
            throw new AccessDenied();
        }
    }
	
    
    @RequestMapping("frontLogin.do")  //前台用户登录功能
    public String frontlogin(Myuser  mu,HttpServletRequest request){
    	MyuserQuery  mq=new MyuserQuery();
    	mq.createCriteria().andLoginEqualTo(mu.getLogin()).andPwdEqualTo(mu.getPwd()).andRoleEqualTo(mu.getRole());
    	
    	List<Myuser> list=  md.selectByExample(mq);
   	       String path="/login.jsp";   
	 
   		if(list!=null&&list.size()>0){  
   			
   		     request.getSession().setAttribute("dangqianyonghu", list.get(0));
   		            request.setAttribute("message","<script>alert('登录成功!')</script>");
   		           path="index.do";
   		        }else{
   		            request.setAttribute("message","<script>alert('登录失败!')</script>");
   		        }
   		    return path; 
    	
    }  
   
    
	@RequestMapping(value="loginaddMyuser.do", method=RequestMethod.POST)// 前端用户注册
	public  String  loginaddMyuser(@RequestParam("file") MultipartFile file,Myuser  myuser ,HttpServletRequest request){
        if (!AccountAccess.isRegistrationRole(myuser.getRole())) {
            throw new AccessDenied();
        }
        myuser.setUid(null);
 
		String msg="操作成功";


		  if(!file.isEmpty()){
		   String fname = storage.storeImage(file); 
		    myuser.setPic("uploadimg/"+fname);
		  }else{
			  myuser.setPic(null); 
		  }
	 int result=   md.insertSelective(myuser); 
		 
    if(result>0){
        request.setAttribute("message","<script>alert('操作成功!')</script>");
    }else{
        request.setAttribute("message","<script>alert('操作失败!')</script>");
    }
    return "login.jsp"; 
	
	}
    
    
	
		@RequestMapping("showfrontMyuser.do")//展示详细用户信息
 	  public String  showfrontMyuser(Integer uid,HttpServletRequest  request,HttpServletResponse response) throws ServletException, IOException{
            requireOwner(request, uid);

			if(request.getSession().getAttribute("dangqianyonghu")==null||uid==null){

				 request.setAttribute("message", "<script>alert('请先登录');<script>");
				 return "login.jsp";
			}
			
			Myuser g=    md.selectByPrimaryKey(uid);
		   		     request.setAttribute("g", g);  
		   		     return "user.jsp"; 
		}
		@RequestMapping("showfrontpwdMyuser.do")//展示详细用户密码信息
	 	  public String  showfrontpwdMyuser(Integer uid,HttpServletRequest  request){
            requireOwner(request, uid);

				Myuser g=    md.selectByPrimaryKey(uid);
			   		     request.setAttribute("g", g);  
			   		     return "user_pwd.jsp"; 
			} 
		
		@RequestMapping(value="updatefrontpwdMyuser.do", method=RequestMethod.POST)
        public String updatefrontpwdMyuser(Myuser myuser, @RequestParam("oldPwd") String oldPwd, HttpServletRequest request) {
            requireOwner(request, myuser.getUid());
            Myuser existing = md.selectByPrimaryKey(myuser.getUid());
            if (existing == null || existing.getPwd() == null || !existing.getPwd().equals(oldPwd)
                    || myuser.getPwd() == null || myuser.getPwd().isEmpty()) {
                throw new AccessDenied();
            }
            Myuser passwordOnly = new Myuser();
            passwordOnly.setUid(existing.getUid());
            passwordOnly.setPwd(myuser.getPwd());
            md.updateByPrimaryKeySelective(passwordOnly);
            return "redirect:showfrontMyuser.do?uid=" + existing.getUid();
        }

        @RequestMapping(value="updatefrontMyuser.do", method=RequestMethod.POST) //更新用户信息
		public String  updatefrontMyuser(@RequestParam("file") MultipartFile file,Myuser  myuser,HttpServletRequest request){
            requireOwner(request, myuser.getUid());
            myuser.setRole(null);
            myuser.setPwd(null);
            myuser.setPic(null); 
			
			MyuserQuery cq=new MyuserQuery();
			    cq.createCriteria().andUidEqualTo(myuser.getUid());
			    String msg="操作成功";

				   
				 
				  if(!file.isEmpty()){
				   String fname = storage.storeImage(file); 
				    myuser.setPic("uploadimg/"+fname);
				  }else{
					  myuser.setPic(null); 
				  } 
			     
			    
			  int result=   md.updateByExampleSelective(myuser, cq);

	         return "showfrontMyuser.do?uid="+myuser.getUid(); 
			  
		}
	
	//经纪人 列表查询
		 
			
			 @RequestMapping("showfrontjingjiren.do")  //前台经纪人列表查询
		public  String  showfrontjingji( Myuser   myuser  ,HttpServletRequest request){
	    	MyuserQuery  mq=new MyuserQuery();
	    	Criteria cc= mq.createCriteria();    
	                cc.andRoleEqualTo("经纪人"); 
			    
			 List<Myuser> list=  md.selectByExample(mq); 
			 request.setAttribute("list", list); 
			
			return "user_jingji.jsp";
		}
    
    
    
    /////////////////////后端处理/////////////////////////////////////////////////////////////////   
    
	 
    @RequestMapping("back/backlogin.do") //后台登陆功能
    public String login(Myuser  mu,HttpServletRequest request){
        if (!AccountAccess.isBackOfficeRole(mu.getRole())) {
            throw new AccessDenied();
        }
    	MyuserQuery  mq=new MyuserQuery();
    	mq.createCriteria().andLoginEqualTo(mu.getLogin()).andPwdEqualTo(mu.getPwd()).andRoleEqualTo(mu.getRole());
    	List<Myuser> list=  md.selectByExample(mq);
   	       String path="login.jsp";   
	 
   		if(list!=null&&list.size()>0){  
   			
   		     request.getSession().setAttribute("dangqianyonghu", list.get(0));
   		            request.setAttribute("message","<script>alert('登录成功!')</script>");
   		           path="index.jsp";
   		        }else{
   		            request.setAttribute("message","<script>alert('登录失败!')</script>");
   		        }
   		    return path;  
    } 
    
    
    @RequestMapping("back/showMyuser.do")  //后台列表查询
	public  String  showEmployee( Myuser   myuser  ,HttpServletRequest request){
    	MyuserQuery  mq=new MyuserQuery();
    	Criteria cc= mq.createCriteria();    
    	if(myuser!=null&&myuser.getName()!=null&&!"".equals(myuser.getName())){
		    	cc.andNameLike("%"+myuser.getName()+"%");
		    }
		    if(myuser!=null&&myuser.getRole()!=null&&!"".equals(myuser.getRole())){
		    	cc.andRoleEqualTo(myuser.getRole());
		    	}
		    mq.setPageNo(myuser.getCurrentPage());
		    mq.setPageSize(myuser.getSize());
		    
		    int count =md.countByExample(mq); //查询记录数
		    myuser.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Myuser> list=  md.selectByExample(mq);
		 request.setAttribute("pager",myuser); 
		 request.setAttribute("list", list); 
		
		return "myuserList.jsp";
	}
	
 
		@RequestMapping(value="back/addMyuser.do",produces="application/json")//添加信息
		@ResponseBody
	public  Map<String, Object>  addMyuser(@RequestParam("file") MultipartFile file,Myuser  myuser ,HttpServletRequest request){
			String msg="操作成功";


			  Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
			  if(user==null){ 
				  Map<String, Object> json = new LinkedHashMap<>();
		          json.put("success", "success");
		          json.put("msg", "登录超时请重新登录"); 
		          json.put("url", "login.jsp"); 

				  return json;  
			   } 
			  if(!file.isEmpty()){
			   String fname = storage.storeImage(file); 
			    myuser.setPic("uploadimg/"+fname);
			  }else{
				  myuser.setPic(null); 
			  }
		 int result=   md.insertSelective(myuser);
			 if(result==0){
				  msg="添加失败";
			 }
		 
		 Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", msg); 

			   return json; 
	        // return "result.jsp";
	}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
	
		@RequestMapping(value="back/delMyuser.do",produces="application/json") //删除信息
		@ResponseBody
   public Map<String, Object>  delMyuser(Integer[]  ids ,HttpServletRequest  request){

			String msg="操作成功";
			if(ids!=null&&ids.length>0){
			try{
				MyuserQuery gq=new MyuserQuery();
				   gq.createCriteria().andUidIn(Arrays.asList(ids));
				   md.deleteByExample(gq);  
			}catch(Exception e){
				msg="数据存在依赖关系不能删除请删除新增加的信息";
			}
			}
			
			Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", msg); 

			  return json;
   }
	
		@RequestMapping("back/toupdateMyuser.do")
   	  public String  showOneMyuser(Integer uid,HttpServletRequest  request){

			Myuser g=    md.selectByPrimaryKey(uid);
		   		     request.setAttribute("g", g);  
		   		     return "myuserUpdate.jsp"; 
		}
		
		@RequestMapping(value="back/updateMyuser.do",produces="application/json")
		@ResponseBody
		public Map<String, Object>  updateMyuser(Myuser  myuser,HttpServletRequest request){
            if (!AccountAccess.isAdmin(currentUser(request)) || myuser.getUid() == null) {
                throw new AccessDenied();
            }
            if (myuser.getPwd() != null && myuser.getPwd().isEmpty()) {
                myuser.setPwd(null);
            } 
			
			MyuserQuery cq=new MyuserQuery();
			    cq.createCriteria().andUidEqualTo(myuser.getUid());
			  int result=   md.updateByExampleSelective(myuser, cq);

	        //  return "redirect:showMyuser.do";
	          
	          
	        
	          //将要被返回到客户端的对象
	          Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", "操作成功"); 

			  return json;
		}
	 
		@RequestMapping(value="back/updatepwd.do", method=RequestMethod.POST, produces="application/json")
        @ResponseBody
        public Map<String, Object> updatepwd(Myuser myuser, @RequestParam("oldPwd") String oldPwd, HttpServletRequest request) {
            requireOwner(request, myuser.getUid());
            Myuser existing = md.selectByPrimaryKey(myuser.getUid());
            Map<String, Object> json = new LinkedHashMap<>();
            if (existing == null || existing.getPwd() == null || !existing.getPwd().equals(oldPwd)
                    || myuser.getPwd() == null || myuser.getPwd().isEmpty()) {
                json.put("success", "error");
                json.put("msg", "原密码不正确或新密码为空");
                return json;
            }
            Myuser passwordOnly = new Myuser();
            passwordOnly.setUid(existing.getUid());
            passwordOnly.setPwd(myuser.getPwd());
            boolean updated = md.updateByPrimaryKeySelective(passwordOnly) > 0;
            json.put("success", updated ? "success" : "error");
            json.put("msg", updated ? "操作成功" : "操作失败");
            return json;
        }

        @RequestMapping("back/topwdMyuser.do")
	   	  public String  showMyuser(Integer uid,HttpServletRequest  request){
                requireOwner(request, uid);
				Myuser g=    md.selectByPrimaryKey(uid);
			   		     request.setAttribute("g", g);  
			   		     return "myuserpwdUpdate.jsp"; 
			}
		
		
    
    
    
	
	
}
