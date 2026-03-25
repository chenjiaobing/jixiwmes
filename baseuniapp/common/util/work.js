/**
 * 常用服务
 * useful server
 */
const  icon_prefix="/static/home/128/"

export const us = {
  data:[
    {
      title:"日报",
      icon:icon_prefix+"richang.png",
      description:"记录每天的工作经验和心得",
      useCount:1000,
	  page:'annotationList'
    }
  ]
}


/**
 * other server 其他服务
 */
export const os = {
  data:[
    {
      title:"新闻中心",
      icon:icon_prefix+"xinwen.png",
      description:"新闻中心",
      useCount:10000,
	  page:'annotationList'
    }
  ]
}
