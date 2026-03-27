const fs = require('fs');
const path = require('path');

// 要搜索的目录
const searchDir = path.join(__dirname, 'src');

// 搜索并修复包含.native修饰符的文件
function fixNativeModifier(dir) {
  const files = fs.readdirSync(dir);
  
  files.forEach(file => {
    const filePath = path.join(dir, file);
    const stats = fs.statSync(filePath);
    
    if (stats.isDirectory()) {
      // 递归搜索子目录
      fixNativeModifier(filePath);
    } else if (stats.isFile() && (file.endsWith('.vue') || file.endsWith('.js'))) {
      // 读取文件内容
      let content = fs.readFileSync(filePath, 'utf8');
      
      // 检查是否包含.native修饰符
      if (content.includes('.native')) {
        // 替换所有.native修饰符
        const fixedContent = content.replace(/\.native/g, '');
        
        // 写回文件
        fs.writeFileSync(filePath, fixedContent, 'utf8');
        console.log(`Fixed: ${filePath}`);
      }
    }
  });
}

// 开始修复
console.log('Starting to fix .native modifiers...');
fixNativeModifier(searchDir);
console.log('Fix completed!');
