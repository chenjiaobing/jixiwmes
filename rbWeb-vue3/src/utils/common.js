// Vue 3 中使用 app.config.globalProperties 替代 Vue.prototype
export default {
  install: function (app, options) {
    // 使用 globalProperties 替代 prototype
    app.config.globalProperties.isMobile = function () {//全局函数1
      let flag = navigator.userAgent.match(/(phone|pad|pod|iPhone|iPod|ios|iPad|Android|Mobile|BlackBerry|IEMobile|MQQBrowser|JUC|Fennec|wOSBrowser|BrowserNG|WebOS|Symbian|Windows Phone)/i)
      return flag;
    };
    app.config.globalProperties.text2 = function () {//全局函数2
      alert('执行成功2');
    };
    app.config.globalProperties.getKernel = function () {// 获取游览器内核
      var u = navigator.userAgent;
      return {
        trident: u.indexOf('Trident') > -1, //IE内核
        presto: u.indexOf('Presto') > -1, //opera内核
        webKit: u.indexOf('AppleWebKit') > -1, //苹果、谷歌内核
        gecko: u.indexOf('Firefox') > -1, //火狐内核Gecko
        mobile: !!u.match(/AppleWebKit.*Mobile.*/), //是否为移动终端
        ios: !!u.match(/\(i[^;]+;( U;)? CPU.+Mac OS X/), //ios
        android: u.indexOf('Android') > -1 || u.indexOf('Linux') > -1, //android
        iPhone: u.indexOf('iPhone') > -1 , //iPhone
        iPad: u.indexOf('iPad') > -1, //iPad
        webApp: u.indexOf('Safari') > -1 //Safari
      };
    };
    app.config.globalProperties.getIeV = function () {// 获取ie版本
      var userAgent = navigator.userAgent; //取得浏览器的userAgent字符串
      var reIE = new RegExp("MSIE (\\d+\\.\\d+);");
      reIE.test(userAgent);
      var fIEVersion = parseFloat(RegExp["$1"]);
      if(userAgent.indexOf('MSIE 6.0')!=-1){
        return "IE6";
      }else if(fIEVersion == 7)
      { return "IE7";}
      else if(fIEVersion == 8)
      { return "IE8";}
      else if(fIEVersion == 9)
      { return "IE9";}
      else if(fIEVersion == 10)
      { return "IE10";}
      else if(userAgent.toLowerCase().match(/rv:([\d.]+)\) like gecko/)){
        return "IE11";
      }
      else
      { return "0"}//IE版本过低
    };
    app.config.globalProperties.handleCompressImage = function(img, type,name,fn) {
      if(window.FileReader){
        let reader = new FileReader();
        // 读取文件
        reader.readAsDataURL(img);
        reader.onload = function(e) {
          let image = new Image(); //新建一个img标签
          image.src = e.target.result;
          image.onload = function() {
            let canvas = document.createElement('canvas');
            let context = canvas.getContext('2d');
            // 定义 canvas 大小，也就是压缩后下载的图片大小
            // let imageWidth = image.width; //压缩后图片的大小
            // let imageHeight = image.height;
            // canvas.width = imageWidth;
            // canvas.height = imageHeight;

            // 图片不压缩，全部加载展示
            // context.drawImage(image, 0, 0);
            // 图片按压缩尺寸载入
            let imageWidth = 500; //压缩后图片的大小
            let imageHeight = 200;
            context.drawImage(image, 0, 0, imageWidth, imageHeight);
            // 图片去截取指定位置载入
            // context.drawImage(image,100, 100, 100, 100, 0, 0, imageWidth, imageHeight);
            let compressImg = canvas.toDataURL(`image/${type}`);
            const base64ToBlob = function(base64Data) {
              let arr = base64Data.split(','),
                fileType = arr[0].match(/:(.*?);/)[1],
                bstr = atob(arr[1]),
                l = bstr.length,
                u8Arr = new Uint8Array(l);

              while (l--) {
                u8Arr[l] = bstr.charCodeAt(l);
              }
              return new Blob([u8Arr], {
                type: fileType
              });
            };
            // blob转file
            const blobToFile = function(newBlob, fileName) {
              newBlob.lastModifiedDate = new Date();
              newBlob.lastModified = new Date().getTime();
              newBlob.uid = new Date().getTime();
              newBlob.name = fileName;
              try {
                let files = new window.File([newBlob], name, {type: type})
                return files;
              }catch (e) {
                let formData = new FormData();
                formData.append('files',newBlob,fileName);
                return formData;
              }
            };
            const blob = base64ToBlob(compressImg);
            const file = blobToFile(blob, name);
            fn && fn(file);
          };
        };
      }else{
        fn && fn(img)
      }
    } // 图片压缩
  }
};
