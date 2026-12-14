package com.controller;

import com.service.FileStorage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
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

import com.dao.FangyuanDao;
import com.dao.MyuserDao;
import com.dao.PinglunDao;
import com.pojo.Fangyuan;
import com.pojo.FangyuanQuery;
import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.pojo.PinglunQuery;
import com.pojo.MyuserQuery.Criteria;
import com.pojo.Pinglun;

import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class FangYuanController {
    @Autowired private com.service.EstateService estate;

    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }

    private String uploadPictures(MultipartFile[] files) {
        if (files == null) return null;
        var names = new java.util.ArrayList<String>();
        for (MultipartFile file : files) if (file != null && !file.isEmpty())
            names.add("uploadimg/" + storage.storeImage(file));
        return names.isEmpty() ? null : String.join(",", names);
    }

    @Autowired
    private FileStorage storage;

    @Autowired
	private FangyuanDao  fd;
    @Autowired
    private MyuserDao  md;
    @Autowired
    private PinglunDao pd;
    
    
    @RequestMapping("index.do")
   	public  String  index( Fangyuan   fangyuan  ,HttpServletRequest request){
       	FangyuanQuery  mq=new FangyuanQuery();
       	com.pojo.FangyuanQuery.Criteria  cc=	mq.createCriteria();  
   		    cc.andStatusEqualTo("未成交").andTypeEqualTo("二手房");
   		 mq.setOrderByClause(" createtime desc");
   		    mq.setPageNo(1);
   		    mq.setPageSize(4);  
   		 List<Fangyuan> ershoulist=  fd.selectByExample(mq);
   		 request.setAttribute("ershoulist", ershoulist); 
   		 request.setAttribute("ershou1", ershoulist.get(0));
   		
   		 mq=new FangyuanQuery();
   		  cc=	mq.createCriteria();  
		    cc.andStatusEqualTo("未成交").andTypeEqualTo("新房");
		    mq.setOrderByClause(" createtime desc");
		    mq.setPageNo(1);
		    mq.setPageSize(4);  
		 List<Fangyuan> xinlist=  fd.selectByExample(mq);
		 request.setAttribute("xinlist", xinlist); 
		 mq=new FangyuanQuery();
		  cc=	mq.createCriteria();  
   		    cc.andStatusEqualTo("未成交").andTypeEqualTo("出租房");
   		    mq.setOrderByClause(" createtime desc");
   		    mq.setPageNo(1);
   		    mq.setPageSize(4);  
   		 List<Fangyuan> chuzulist=  fd.selectByExample(mq);
   		 request.setAttribute("chuzulist", chuzulist); 
   		
   		return "index.jsp";
   	}
    
	@RequestMapping("toshowFangyuan.do")//展示房源的详细信息
 	  public String  toshowFangyuan(Integer fid,HttpServletRequest  request){ 
			
			Fangyuan g=    fd.selectByPrimaryKey(fid);
			  String [] pics=  g.getPics().split(",");//按照逗号拆分
			   List<String> piclist=Arrays.asList(pics);
			        request.setAttribute("piclist", piclist);//图片的集合
		   		     request.setAttribute("g", g); 
		   		    
		   		     
		   		     
		 //查询 展示 房源评论信息
		   PinglunQuery  pq=new PinglunQuery();
		       pq.createCriteria().andFidEqualTo(fid);
		       pq.setOrderByClause(" createtime desc ");
		       List<Pinglun> plist=  pd.selectByExample(pq);
		   		     request.setAttribute("plist",	plist);
		   		     
		   		     
		   		     return "proinfo.jsp"; 
		}
    
    
	//通过点击经理人 进入此方法  
	@RequestMapping("showfrontFangyuan.do")
   	public  String  showfrontFangyuan( Integer uid, Fangyuan   fangyuan  ,HttpServletRequest request){
       	FangyuanQuery  mq=new FangyuanQuery();
       	com.pojo.FangyuanQuery.Criteria  cc=	mq.createCriteria();  
   		    cc.andWeituorenidEqualTo(uid);//委托人是当前经济人 
   		 com.pojo.FangyuanQuery.Criteria  ccc=	mq.createCriteria(); 
   		    ccc.andFaburenidEqualTo(uid);//发布人是当前经济人  
   		 mq.or(ccc);
   		 mq.setOrderByClause(" createtime desc"); 
   		  
   		 List<Fangyuan> list=  fd.selectByExample(mq);
   		 request.setAttribute("list", list); 
   		 
   		FangyuanQuery  mq2=new FangyuanQuery();//查询出最新发布的4条未成交的房源信息进行推荐
   		  mq2.createCriteria().andStatusEqualTo("未成交");
           mq2.setOrderByClause(" createtime desc"); 
           mq2.setPageNo(1);
           mq2.setPageSize(4);
   		  
   		 List<Fangyuan> newlist=  fd.selectByExample(mq2);
   		 request.setAttribute("newlist", newlist);  
   		
   		return "prolist_jingji.jsp";
   	}
    
    
	//在主页中通过条件筛选 进入此方法  
	@RequestMapping("showfronttiaojianFangyuan.do")
   	public  String  showfronttiaojianFangyuan( String type,String area,String huxing ,String money,String startmoney,
   			String endmoney,String mianji,HttpServletRequest request){
       	FangyuanQuery  mq=new FangyuanQuery();
       	com.pojo.FangyuanQuery.Criteria  cc=	mq.createCriteria();  
   		    cc.andStatusEqualTo("未成交"); 
   		 mq.setOrderByClause(" createtime desc"); 



   		 if(type!=null&&!"".equals(type)){//按 类型查找 出租房 二手 房  新房
   			   cc.andTypeEqualTo(type); 
   		 }
   		 if(area!=null&&!"".equals(area)){//按区域查找
 			   cc.andAreaEqualTo(area);
 		 }
   		 if(huxing!=null&&!"".equals(huxing)){//按户型查找
			   cc.andHuxingEqualTo(huxing);
		 }
   		 if(startmoney!=null&&!"".equals(startmoney)  ){//租金大于等于起始金额
   			 BigDecimal bd=new BigDecimal(startmoney);
   			  cc.andRentpriceGreaterThanOrEqualTo(bd);
   		 }
   		 if(endmoney!=null&&!"".equals(endmoney)  ){ //租金小于等于结束金额
   			 BigDecimal bd=new BigDecimal(endmoney);
   			  cc.andRentpriceLessThanOrEqualTo(bd);
   		 }
   		 //按面积查询
   		 if(mianji!=null&&!"".equals(mianji)){
   			String[] mm= mianji.split("~");
   			cc.andMianjiBetween(Double.parseDouble(mm[0]), Double.parseDouble(mm[1]));   			
   			
   		 }


   		 List<Fangyuan> list=  fd.selectByExample(mq);
   		 request.setAttribute("list", list); 
   		 request.setAttribute("type", type);
   		 request.setAttribute("area", area);
   		 request.setAttribute("huxing", huxing);
   		 request.setAttribute("money", startmoney+"-"+endmoney);//金额范围
   		 request.setAttribute("mianji", mianji);
   		 
   		FangyuanQuery  mq2=new FangyuanQuery();//查询出最新发布的4条未成交的房源信息进行推荐
   		  mq2.createCriteria().andStatusEqualTo("未成交");
           mq2.setOrderByClause(" createtime desc"); 
           mq2.setPageNo(1);
           mq2.setPageSize(4);
   		  
   		 List<Fangyuan> newlist=  fd.selectByExample(mq2);
   		 request.setAttribute("newlist", newlist);  
   		
   		return "prolist_cha.jsp";
   	}
	
	
	
		@RequestMapping("jubao.do")//举报房源
	  public String  jubaoFangyuan(Integer fid,HttpServletRequest  request){  
			
			Fangyuan g=    fd.selectByPrimaryKey(fid); 
			  String [] pics=  g.getPics().split(",");//按照逗号拆分
			   List<String> piclist=Arrays.asList(pics);
			        request.setAttribute("piclist", piclist);//图片的集合
		   		     		   		     
		   		  FangyuanQuery fq=new FangyuanQuery();//更新举报数量
					 fq.createCriteria().andFidEqualTo(fid);
					 Fangyuan ff=new Fangyuan();
					 if(g.getXujiacount()==null){
				     ff.setXujiacount(1);
				     g.setXujiacount(1);//展示时也是+1之后的
					 }else{
						 ff.setXujiacount( g.getXujiacount()+1);	
						 g.setXujiacount(g.getXujiacount()+1);
					 }
					 fd.updateByExampleSelective(ff, fq);
					 request.setAttribute("g", g);  
   
		 //查询 展示 房源评论信息
		   PinglunQuery  pq=new PinglunQuery();
		       pq.createCriteria().andFidEqualTo(fid);
		       pq.setOrderByClause(" createtime desc ");
		       List<Pinglun> plist=  pd.selectByExample(pq);
		   		     request.setAttribute("plist",	plist);
		   		     
		   		     
		   		     return "proinfo.jsp"; 
		}
	
	
	
	
    
	
	@org.springframework.web.bind.annotation.PostMapping("addfrontFangyuan.do")
    public String addfrontFangyuan(@RequestParam(value="files", required=false) MultipartFile[] files, Fangyuan input, HttpServletRequest request) {
        Myuser user = com.service.EstateService.requireActor(actor(request));
        estate.publish(user, input, uploadPictures(files));
        return "redirect:showfrontFangyuan.do?uid=" + user.getUid();
    }

    @RequestMapping("tofrontAddFangyuan.do")
	public String tofrontAddFangyuan(HttpServletRequest request){
		  Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
		  if(user==null){ 
			 request.setAttribute("msg", "登录超时请重新登录");
	           return "result.jsp";
		   }   
		
		
		MyuserQuery mq=new MyuserQuery();//委托人列表  委托人 默认是自己 当前用户 其余的都是经纪人
	 Criteria mc=	mq.createCriteria();
	          mc.andRoleEqualTo("经纪人");
	 
	 
	List<Myuser>list=	  md.selectByExample(mq);

		request.setAttribute("mlist", list);//用户列表
		return "fangyuanfrontadd.jsp";
	}
	
	
	@org.springframework.web.bind.annotation.PostMapping("delmyFangyuan.do")
    public String delmyFangyuan(Integer[] ids, HttpServletRequest request) {
        Myuser user = com.service.EstateService.requireActor(actor(request));
        estate.withdrawAll(user, ids);
        return "redirect:showfrontFangyuan.do?uid=" + user.getUid();
    }

    @RequestMapping("back/showFangyuan.do")
	public  String  showFangyuan( Fangyuan   fangyuan  ,HttpServletRequest request){
    	FangyuanQuery  mq=new FangyuanQuery();
    	com.pojo.FangyuanQuery.Criteria  cc=	mq.createCriteria();   
    	if(fangyuan!=null&&fangyuan.getTitle()!=null&&!"".equals(fangyuan.getTitle())){//标题
    		    cc.andTitleLike("%"+fangyuan.getTitle()+"%");
		    }
		    if(fangyuan!=null&&fangyuan.getType()!=null&&!"".equals(fangyuan.getType())){//房源类型  出租房二手房 新房
		    	cc.andTypeEqualTo(fangyuan.getType());
		    	}
		    if(fangyuan!=null&&fangyuan.getStatus()!=null&&!"".equals(fangyuan.getStatus())){//房源状态已成交 未成交 委托审核
		    	cc.andStatusEqualTo(fangyuan.getStatus());
		    	}
		    mq.setPageNo(fangyuan.getCurrentPage());
		    mq.setPageSize(fangyuan.getSize());
		    
		    int count =fd.countByExample(mq); //查询记录数
		    fangyuan.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Fangyuan> list=  fd.selectByExample(mq);
		 request.setAttribute("pager",fangyuan); 
		 request.setAttribute("list", list); 
		
		return "fangyuanList.jsp";
	}
    
 
    @RequestMapping("back/showmyFangyuan.do")
	public  String  showmyFangyuan( Fangyuan   fangyuan  ,HttpServletRequest request){
    	 Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
		  if(user==null){ 
			 request.setAttribute("msg", "登录超时请重新登录");
	           return "result.jsp";
		   }   
    	
    	FangyuanQuery  mq=new FangyuanQuery();
    com.pojo.FangyuanQuery.Criteria  cc=	mq.createCriteria();   
    	if(fangyuan!=null&&fangyuan.getTitle()!=null&&!"".equals(fangyuan.getTitle())){//标题
    		    cc.andTitleLike("%"+fangyuan.getTitle()+"%");
		    }
		    if(fangyuan!=null&&fangyuan.getType()!=null&&!"".equals(fangyuan.getType())){//房源类型  出租房二手房 新房
		    	cc.andTypeEqualTo(fangyuan.getType());
		    	}
		    if(fangyuan!=null&&fangyuan.getStatus()!=null&&!"".equals(fangyuan.getStatus())){//房源状态已售出 未售出 委托审核
		    	cc.andStatusEqualTo(fangyuan.getStatus());
		    	}
		    mq.setPageNo(fangyuan.getCurrentPage());
		    mq.setPageSize(fangyuan.getSize());
		    //我的房源需要限定 我发布的或者 是委托给我的
		    cc.andWeituorenidEqualTo(user.getUid());
		    com.pojo.FangyuanQuery.Criteria  cc2=mq.createCriteria();
		    cc2.andFaburenidEqualTo(user.getUid()); 
		    if(fangyuan!=null&&fangyuan.getTitle()!=null&&!"".equals(fangyuan.getTitle())){//标题
    		    cc2.andTitleLike("%"+fangyuan.getTitle()+"%");
		    }
		    if(fangyuan!=null&&fangyuan.getType()!=null&&!"".equals(fangyuan.getType())){//房源类型  出租房二手房 新房
		    	cc2.andTypeEqualTo(fangyuan.getType());
		    	}
		    if(fangyuan!=null&&fangyuan.getStatus()!=null&&!"".equals(fangyuan.getStatus())){//房源状态已售出 未售出 委托审核
		    	cc2.andStatusEqualTo(fangyuan.getStatus());
		    	}
		    mq.or(cc2);
		    
		    int count =fd.countByExample(mq); //查询记录数
		    fangyuan.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Fangyuan> list=  fd.selectByExample(mq);
		 request.setAttribute("pager",fangyuan); 
		 request.setAttribute("list", list); 
		
		return "fangyuanmyList.jsp";
	}
    
    
    
		@org.springframework.web.bind.annotation.PostMapping(value="back/addFangyuan.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> addFangyuan(@RequestParam(value="files", required=false) MultipartFile[] files, Fangyuan input, HttpServletRequest request) {
        Myuser user = com.service.EstateService.requireActor(actor(request));
        estate.publish(user, input, uploadPictures(files));
        return Map.of("success","success","msg","操作成功");
    }

    @RequestMapping("back/toAddFangyuan.do")
		public String toAdd(HttpServletRequest request){
			  Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
			  if(user==null){ 
				 request.setAttribute("msg", "登录超时请重新登录");
		           return "result.jsp";
			   }   
			
			
			MyuserQuery mq=new MyuserQuery();//委托人列表  委托人 默认是自己 当前用户 其余的都是经纪人
		 Criteria mc=	mq.createCriteria();
		          mc.andRoleEqualTo("经纪人");
		 
		 
		List<Myuser>list=	  md.selectByExample(mq);

			request.setAttribute("mlist", list);//用户列表
			return "fangyuanAdd.jsp";
		}
		
		
		
		
		
		
		
		
		
		
		
		
	
		@org.springframework.web.bind.annotation.PostMapping(value="back/delFangyuan.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> delFangyuan(Integer[] ids, HttpServletRequest request) {
        estate.withdrawAll(actor(request), ids);
        return Map.of("success","success","msg","房源已下架");
    }

    @RequestMapping("back/toupdateFangyuan.do")
   	  public String  showOneFangyuan(Integer fid,HttpServletRequest  request){
			  Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
			  if(user==null){ 
				 request.setAttribute("msg", "登录超时请重新登录");
		           return "result.jsp";
			   }   
			
			MyuserQuery mq=new MyuserQuery();//委托人列表  委托人 默认是自己 当前用户 其余的都是经纪人
		 Criteria mc=	mq.createCriteria();
		          mc.andRoleEqualTo("经纪人");
		 
		 
		List<Myuser>list=	  md.selectByExample(mq);

			request.setAttribute("mlist", list);//用户列表
			
			Fangyuan g = estate.manageable(actor(request), fid);
		   		     request.setAttribute("g", g);  
		   		     return "fangyuanUpdate.jsp"; 
		}
		
		@org.springframework.web.bind.annotation.PostMapping(value="back/updateFangyuan.do", produces="application/json")
    @ResponseBody
    public Map<String,Object> updateFangyuan(@RequestParam(value="files", required=false) MultipartFile[] files, Fangyuan input, HttpServletRequest request) {
        estate.manageable(actor(request), input.getFid());
        estate.edit(actor(request), input.getFid(), input, uploadPictures(files));
        return Map.of("success","success","msg","资料已更新");
    }

    @org.springframework.web.bind.annotation.PostMapping("back/updateFangyuantongguo.do")
    public String updateFangyuantongguo(Fangyuan input, HttpServletRequest request) {
        estate.transition(actor(request), input.getFid(), com.domain.ListingStatus.AVAILABLE);
        request.setAttribute("msg", "审核通过");
        return "result.jsp";
    }

    @RequestMapping(value="back/ajaxtongjifangyuanshuliang.do",produces="application/json")
		@ResponseBody
		public Map<String, Object>  ajaxtongjifangyuanshuliang(Fangyuan  fangyuan ,HttpServletRequest request){
			String msg="操作成功";
			  Myuser user=(Myuser) request.getSession().getAttribute("dangqianyonghu"); 
			  if(user==null){ 
				  Map<String, Object> json = new LinkedHashMap<>();
		          json.put("success", "nosession");
		          json.put("msg", "登录超时请重新登录"); 
		          json.put("url", "login.jsp"); 

				  return json;  
			   }  
			
			FangyuanQuery cq=new FangyuanQuery();
			   
			 List<Fangyuan> list=   fd.selectByExample(cq);
	    int ershoufang=0;
	    int xinfang=0;
	    int chuzufang=0;
	            for(Fangyuan f:list){
	                if("二手房".equals(f.getType())){
	                	ershoufang++;
	                }else  if("新房".equals(f.getType())){
	                	xinfang++;
	                }else  if("出租房".equals(f.getType())){
	                	chuzufang++;
	                }	 
	            }
	            
	            
			   
	           
	        
	          //将要被返回到客户端的对象
	          Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", "操作成功"); 
	          json.put("exc", ershoufang+","+xinfang+","+chuzufang);//房源数量统计

			  return json;
		}	
		
		
	
    
    
	
	
}
