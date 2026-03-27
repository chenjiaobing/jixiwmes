import {Modal, notification} from 'ant-design-vue'
import Vue from 'vue'
// message as Message,
import {Message} from 'element-ui'
import App from "../../App";
var CreatedOKLodop7766 = null, CLodopIsLocal;

//====判断是否需要 Web打印服务CLodop:===
//===(不支持插件的浏览器版本需要用它)===
function needCLodop() {
  try {
    var ua = navigator.userAgent;
    if (ua.match(/Windows\sPhone/i))
      return true;
    if (ua.match(/iPhone|iPod/i))
      return true;
    if (ua.match(/Android/i))
      return true;
    if (ua.match(/Edge\D?\d+/i))
      return true;

    var verTrident = ua.match(/Trident\D?\d+/i);
    var verIE = ua.match(/MSIE\D?\d+/i);
    var verOPR = ua.match(/OPR\D?\d+/i);
    var verFF = ua.match(/Firefox\D?\d+/i);
    var x64 = ua.match(/x64/i);
    if ((!verTrident) && (!verIE) && (x64))
      return true;
    else if (verFF) {
      verFF = verFF[0].match(/\d+/);
      if ((verFF[0] >= 41) || (x64))
        return true;
    } else if (verOPR) {
      verOPR = verOPR[0].match(/\d+/);
      if (verOPR[0] >= 32)
        return true;
    } else if ((!verTrident) && (!verIE)) {
      var verChrome = ua.match(/Chrome\D?\d+/i);
      if (verChrome) {
        verChrome = verChrome[0].match(/\d+/);
        if (verChrome[0] >= 41)
          return true;
      }
    }
    return false;
  } catch (err) {
    return true;
  }
}

//====页面引用CLodop云打印必须的JS文件,用双端口(8000和18000）避免其中某个被占用：====
if (needCLodop()) {
  var src1 = "http://localhost:8000/CLodopfuncs.js?priority=1";
  var src2 = "http://localhost:18000/CLodopfuncs.js?priority=0";

  var head = document.head || document.getElementsByTagName("head")[0] || document.documentElement;
  var oscript = document.createElement("script");
  oscript.src = src1;
  head.insertBefore(oscript, head.firstChild);
  oscript = document.createElement("script");
  oscript.src = src2;
  head.insertBefore(oscript, head.firstChild);
  CLodopIsLocal = !!((src1 + src2).match(/\/\/localho|\/\/127.0.0./i));
}

//====获取LODOP对象的主过程：====
export function getLodop(oOBJECT, oEMBED) {
  var strCLodopInstall = "<br><font color='#FF00FF'>Web打印服务CLodop未安装启动，点击这里<a href='/static/lodop/CLodop_Setup_for_Win32NT.zip' target='_self'>下载执行安装</a>" +
    "<br>（若此前已安装过，可<a href='CLodop.protocol:setup' target='_self'>点这里直接再次启动</a>），成功后请刷新本页面。</font>";
  var strCLodopUpdate = "<div class='update_clodop_ddd'><br><font color='#FF00FF'>Web打印服务CLodop需升级!点击这里<a href='/static/lodop/CLodop_Setup_for_Win32NT.zip' target='_self'>执行升级</a>,升级后请刷新页面。</font></div>";
  var LODOP;
  try {
    try {
      LODOP = getCLodop();
    } catch (err) {
    }
    if (!LODOP && document.readyState !== "complete") {
      alert("网页还没下载完毕，请稍等一下再操作.");
      return;
    }
    // const h = Vue.prototype.$compile;
    // h => h(App)

    if (!LODOP) {
      // Message({
      //   message: strCLodopInstall,
      //   type: 'error',
      //   showClose: true,
      //   dangerouslyUseHTMLString: true,
      //   duration: 3000,
      //   customClass: 'zZindex'
      // })
      notification.open({
        message: '打印提示',
        description: (h) => {
          return h('div', null, [
            h('p', {domProps:{innerHTML:strCLodopInstall}}, null)
          ])
        },
        duration:null
      });
      return;
    }else {
      if (CLODOP.CVERSION < "4.1.2.2") {
        // Message({
        //   message: strCLodopUpdate,
        //   type: 'error',
        //   showClose: true,
        //   dangerouslyUseHTMLString: true,
        //   duration: 3000,
        //   customClass: 'zZindex'
        // })
        notification.open({
          message: '打印提示',
          description: (h) => {
            return h('div', null, [
              h('p', {domProps:{innerHTML:strCLodopUpdate}}, null)
            ])
          },
          duration:null
        });
      }
      if (oEMBED && oEMBED.parentNode)
        oEMBED.parentNode.removeChild(oEMBED);
      if (oOBJECT && oOBJECT.parentNode)
        oOBJECT.parentNode.removeChild(oOBJECT);
    }


    //===如下空白位置适合调用统一功能(如注册语句、语言选择等):===
    LODOP.SET_LICENSES("深圳市智腾达软件技术有限公司","690081982D8ADD72C55DFF680D8CCD64051","深圳市智騰達軟件技術有限公司","0E3649F8FADC4EF8A2E52AAC79BB14DA1D0");
    LODOP.SET_LICENSES("THIRD LICENSE","","Shenzhen zhitengda Software Technology Co., Ltd","EA5B05134B640E3FA29FAEC7C7DEE5F1FCD");
    //=======================================================
    return LODOP;
  } catch (err) {
    alert("getLodop出错:" + err);
  }
}
export default {getLodop}
