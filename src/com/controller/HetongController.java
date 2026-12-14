package com.controller;

import com.service.FileStorage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.URLEncoder;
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

import com.dao.BaikeDao;
import com.dao.HetongDao;
import com.dao.MyuserDao;
import com.pojo.Baike;
import com.pojo.BaikeQuery;
import com.pojo.BaikeQuery.Criteria;
import com.pojo.Hetong;
import com.pojo.HetongQuery;
import com.pojo.Myuser;
import com.pojo.MyuserQuery; 

import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class HetongController {
    @Autowired
    private FileStorage storage;

    @Autowired
	private HetongDao  hd;
    
	
    @RequestMapping("showfrontHetong.do")//前台展示合同
   	public  String  showfrontHetong( Hetong   hetong  ,HttpServletRequest request){
       	HetongQuery  mq=new HetongQuery();
         
   		 List<Hetong> list=  hd.selectByExample(mq); 
   		 request.setAttribute("list", list); 
   		
   		return "hetongfrontList.jsp";
   	}
    
    @RequestMapping("xiazai.do")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> download(Hetong ht) {
        if (ht.getPath() == null || ht.getPath().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        HetongQuery query = new HetongQuery();
        query.createCriteria().andPathEqualTo(ht.getPath());
        if (hd.countByExample(query) == 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }
        org.springframework.core.io.Resource resource = storage.readContract(ht.getPath());
        return org.springframework.http.ResponseEntity.ok()
            .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
            .header("X-Content-Type-Options", "nosniff")
            .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                org.springframework.http.ContentDisposition.attachment()
                    .filename(resource.getFilename(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
            .body(resource);
    }

    @RequestMapping("back/showHetong.do")
	public  String  showHetong( Hetong   hetong  ,HttpServletRequest request){
    	HetongQuery  mq=new HetongQuery();
    	  
    	 if(hetong!=null&&hetong.getTitle()!=null&&!"".equals(hetong.getTitle())){
		    	mq.createCriteria().andTitleLike("%"+hetong.getTitle()+"%");
		    	}
    	
    	    mq.setPageNo(hetong.getCurrentPage());
		    mq.setPageSize(hetong.getSize());
		    
		    int count =hd.countByExample(mq); //查询记录数
		    hetong.setTotalCount(count); //设置查询出来的总记录条数
		    
		 List<Hetong> list=  hd.selectByExample(mq);
		 request.setAttribute("pager",hetong); 
		 request.setAttribute("list", list); 
		
		return "hetongList.jsp";
	}
	
 
		@RequestMapping(value="back/addHetong.do",produces="application/json")//添加信息
		@ResponseBody
	public  Map<String, Object>  addHetong(@RequestParam("file") MultipartFile file,Hetong  hetong ,HttpServletRequest request){


			String msg="操作成功";


			  if(!file.isEmpty()){
			   String fname = storage.storeContract(file);
                hetong.setPath(fname);//存文件名称
			  }else{
				  hetong.setPath(null); 
			  }	 
		 int result=  hd.insertSelective(hetong);
			 if(result==0){
				  msg="添加失败";
			 }
		 
		 Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", msg); 

			   return json; 
	         // return "操作成功";
	           // return "result.jsp";
	}
		 
	
		@RequestMapping(value="back/delHetong.do",produces="application/json") //删除信息
		@ResponseBody
   public Map<String, Object>  delHetong(Integer[]  ids ,HttpServletRequest  request){

			String msg="操作成功";
			if(ids!=null&&ids.length>0){
			try{
				HetongQuery gq=new HetongQuery();
				   gq.createCriteria().andHidIn(Arrays.asList(ids));
				   hd.deleteByExample(gq);  
			}catch(Exception e){
				msg="数据存在依赖关系不能删除请删除新增加的信息";
			}
			}
			
			Map<String, Object> json = new LinkedHashMap<>();
	          json.put("success", "success");
	          json.put("msg", msg); 

			  return json;
   }
		 
	
}
