// ws://127.0.0.1:5000；wss://127.0.0.1:18653
import store from '@/store'
let websock = null
let global_callback = null
let wsuri = "ws://127.0.0.1:5000" // pdd 连接地址
// let printerName = "" // 默认打印机名称
function createWebSocket(callback) {
  console.log(websock)
  // console.log('callback', callback)
  if("WebSocket" in window){
    initWebSocket(callback);
  }else{
    alert('当前浏览器不支持WebSocket，无法打印拼多多电子面单');
  }
}

function initWebSocket(callback) {
  console.log('初始化WebSocket')
  global_callback = callback;
  if(websock != null) {
    websocketOpen(global_callback)
    return
  }
  // 初始化websocket
  websock = new WebSocket(wsuri);
  websock.onmessage = function (e) {
    // console.log('接收数据消息:',e)
    websocketonmessage(e);
  };
  websock.onclose = function (e) {
    websocketclose(e);
  };
  websock.onopen = function () {
    websocketOpen(global_callback);
  };
  // 连接发生错误的回调方法
  websock.onerror = function (err) {
    console.log(err)
    // console.log("WebSocket连接发生错误");
    alert('拼多多电子面单打印控件连接失败，请确定本地拼多多打印控件是否有启动')
  };
}

// 实际调用的方法
async function sendSock(agentData) {
  if(!websock) return
  // 发送消息前获取连接打印机
  // console.log('websock.readyState', websock.readyState)
  // console.log('websock.OPEN', websock.OPEN)
  // console.log('websock.CONNECTING', websock.CONNECTING)
  // CONNECTING：值为0，表示正在连接。
  // OPEN：      值为1，表示连接成功，可以通信了。
  // CLOSING：   值为2，表示连接正在关闭。
  // CLOSED：    值为3，表示连接已经关闭，或者打开连接失败
  if (websock.readyState === websock.OPEN) {
    // console.log(1)
    // 若是ws开启状态
    websocketsend(agentData);
  } else if (websock.readyState === websock.CONNECTING) {
    // console.log(2)
    setTimeout(function () {
      sendSock(agentData);
    }, 1000);
  } else {
    // console.log(3)
    setTimeout(function () {
      sendSock(agentData);
    }, 1000);
  }
}

function closeSock() {
  websock && websock.close();
  websock = null
  global_callback = null
}

// 数据接收
async function websocketonmessage(msg) {
  // 收到信息为Blob类型时
  let result = null;
  // debugger
  if (msg.data instanceof Blob) {
    const reader = new FileReader();
    reader.readAsText(msg.data, "UTF-8");
    reader.onload = async (e) => {
      result = JSON.parse(reader.result);
      await setPrinterName(result)
      await global_callback(result);
    };
  } else {
    result = JSON.parse(msg.data);
    await setPrinterName(result)
    await global_callback(result);
  }
}

function setPrinterName(result){
  // 设置连接打印机名称
  const {requestID} = result
  if(requestID == '0'){
    const {defaultPrinter, printers} = result
    // printerName = defaultPrinter || (printers.length && printers[0].name)
    store.dispatch('setPrinterName', defaultPrinter || (printers.length && printers[0].name))
  }
}


// 数据发送
async function websocketsend(agentData) {
  await setTimeout(() => {
    websock.send(JSON.stringify(agentData));
  }, 1000)
}

// 关闭
function websocketclose(e) {
  console.log("connection closed (" + e.code + ")");
}
// 0 - 连接成功返回
function websocketOpen(callback) {
  callback({code:true, type:0, message:"websocket connection open"})
}

export {sendSock, createWebSocket, closeSock};
