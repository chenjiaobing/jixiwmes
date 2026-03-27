import { message } from 'ant-design-vue/es';
// import defaultSettings from '../defaultSettings';

let lessNodesAppended;

const colorList = [
  {
    key: 'black', color: '#282837',
  },
  {
    key: 'white', color: '#F2F5F8',
  },
  // {
  //   key: '薄暮', color: '#F5222D',
  // },
  // {
  //   key: '火山', color: '#FA541C',
  // },
  // {
  //   key: '日暮', color: '#FAAD14',
  // },
  // {
  //   key: '明青', color: '#13C2C2',
  // },
  // {
  //   key: '极光绿', color: '#5D5FEF',
  // },
  // {
  //   key: '拂晓蓝', color: '#1890FF',
  // },
  // {
  //   key: '极客蓝', color: '#2F54EB',
  // },
  // {
  //   key: '酱紫', color: '#722ED1',
  // },
  // {
  //   key: '紫色', color: '#9155fd',
  // },
];


const updateTheme = primaryColor => {
  // Don't compile less in production!
  /* if (process.env.NODE_ENV === 'production') {
    return;
  } */
  // Determine if the component is remounted
  if (!primaryColor) {
    return;
  }
  const hideMessage = message.loading('正在编译主题！', 0);
  // console.info(`正在编译主题!`)
  function buildIt() {
    // 正确的判定less是否已经加载less.modifyVars可用
    if (!window.less || !window.less.modifyVars) {
      return;
    }
    let fontColor = ''
    let borderColor = ''
    let dialogColor = ''
    let cardColor = ''
    let inputColor = ''
    let oddtableColor = ''
    let modalinputColor = ''
    let aColor = ''
    console.log(primaryColor,'--------------------------------------');
    if (primaryColor == '#282837') {
      fontColor = '#F2F5F8'
      borderColor = '#47494B'
      dialogColor = '#070707'
      cardColor = '#282837'
      inputColor = '#737373'
      oddtableColor = '#47494C'
      modalinputColor = '#d9d9d9'
      aColor = '#1AE4CC'
    }else if(primaryColor == '#F2F5F8'){
      fontColor = '#282837'
      borderColor = '#DBDBDC'
      dialogColor = '#fff'
      cardColor = '#fff'
      inputColor = '#fff'
      oddtableColor = '#F5F5F5'
      modalinputColor = '#fff'
      aColor = '#5D5FEF'
    }else{
      fontColor = '#000'
      borderColor = '#DBDBDC'
      dialogColor = '#fff'
      cardColor = '#fff'
      inputColor = '#fff'
      oddtableColor = '#F5F5F5'
      modalinputColor = '#fff'
      aColor = '#5D5FEF'
    }
    console.log(primaryColor,'primaryColor');
    console.log(fontColor,'fontColor');  
    // less.modifyVars可用
    window.less.modifyVars({
        '@background-color': primaryColor,
        '@font-color':fontColor,
        '@border-color':borderColor,
        '@dialog-background-color':dialogColor,
        '@card-color':cardColor,
        '@input-color':inputColor,
        '@oddtable-color':oddtableColor,
        '@modalinput-color':modalinputColor,//模态框下的input输入框背景颜色
        '@a-color':aColor//表格下的a标签颜色
      })
      .then(() => {
        hideMessage();
      })
      .catch(() => {
        message.error('Failed to update theme');
        hideMessage();
      });

  }


  if (!lessNodesAppended) {
    // insert less.js and color.less
    const lessStyleNode = document.createElement('link');
    const lessConfigNode = document.createElement('script');
    const lessScriptNode = document.createElement('script');
    lessStyleNode.setAttribute('rel', 'stylesheet/less');
    lessStyleNode.setAttribute('href', __webpack_public_path__ + 'color.less')
    lessConfigNode.innerHTML = `
      window.less = {
        async: true,
        env: 'production',
        javascriptEnabled: true
      };
    `;
    lessScriptNode.src = 'https://gw.alipayobjects.com/os/lib/less.js/3.8.1/less.min.js';
    lessScriptNode.async = true;
    lessScriptNode.onload = () => {
      buildIt();
      lessScriptNode.onload = null;
    };
    document.body.appendChild(lessStyleNode);
    document.body.appendChild(lessConfigNode);
    document.body.appendChild(lessScriptNode);
    lessNodesAppended = true;
  } else {
    buildIt();
  }
};

const updateColorWeak = colorWeak => {
  // document.body.className = colorWeak ? 'colorWeak' : '';
  colorWeak ? document.body.classList.add('colorWeak') : document.body.classList.remove('colorWeak')
};

export { updateTheme, colorList, updateColorWeak }