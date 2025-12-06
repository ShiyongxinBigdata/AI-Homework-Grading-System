/**
 * 图片压缩工具
 * 将图片压缩到指定大小以内
 */

/**
 * 压缩图片文件
 * @param {File} file - 原始图片文件
 * @param {Object|number} optionsOrMaxSize - 配置项或最大文件大小(MB)
 * @param {number} optionsOrMaxSize.maxSizeMB - 最大文件大小(MB)，默认2MB
 * @param {number} optionsOrMaxSize.maxWidthOrHeight - 最大宽高，默认1920
 * @param {number} optionsOrMaxSize.quality - 初始压缩质量，默认0.8
 * @returns {Promise<File>} 压缩后的文件
 */
export async function compressImage(file, optionsOrMaxSize = {}) {
  // 支持简单调用 compressImage(file, 2) 或 compressImage(file, { maxSizeMB: 2 })
  const options = typeof optionsOrMaxSize === 'number' 
    ? { maxSizeMB: optionsOrMaxSize } 
    : optionsOrMaxSize;
    
  const {
    maxSizeMB = 2,
    maxWidthOrHeight = 1920,
    quality = 0.8
  } = options;

  const maxSizeBytes = maxSizeMB * 1024 * 1024;

  // 如果文件已经小于目标大小，直接返回
  if (file.size <= maxSizeBytes) {
    console.log(`[压缩] ${file.name} 已小于 ${maxSizeMB}MB，跳过压缩`);
    return file;
  }

  console.log(`[压缩] 开始压缩 ${file.name}，原始大小: ${(file.size / 1024 / 1024).toFixed(2)}MB`);

  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    
    reader.onload = (e) => {
      const img = new Image();
      
      img.onload = () => {
        // 计算新尺寸
        let { width, height } = img;
        
        if (width > maxWidthOrHeight || height > maxWidthOrHeight) {
          if (width > height) {
            height = Math.round(height * maxWidthOrHeight / width);
            width = maxWidthOrHeight;
          } else {
            width = Math.round(width * maxWidthOrHeight / height);
            height = maxWidthOrHeight;
          }
        }

        // 创建 canvas 进行压缩
        const canvas = document.createElement('canvas');
        canvas.width = width;
        canvas.height = height;
        
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, width, height);

        // 递归压缩直到满足大小要求
        compressToSize(canvas, file.name, maxSizeBytes, quality)
          .then(resolve)
          .catch(reject);
      };

      img.onerror = () => {
        reject(new Error('图片加载失败'));
      };

      img.src = e.target.result;
    };

    reader.onerror = () => {
      reject(new Error('文件读取失败'));
    };

    reader.readAsDataURL(file);
  });
}

/**
 * 递归压缩到目标大小
 */
function compressToSize(canvas, fileName, maxSizeBytes, quality) {
  return new Promise((resolve, reject) => {
    // 使用 toBlob 进行压缩
    canvas.toBlob(
      (blob) => {
        if (!blob) {
          reject(new Error('压缩失败'));
          return;
        }

        console.log(`[压缩] 质量 ${quality.toFixed(2)}，大小: ${(blob.size / 1024 / 1024).toFixed(2)}MB`);

        if (blob.size <= maxSizeBytes || quality <= 0.1) {
          // 满足条件或质量已经很低，返回结果
          const compressedFile = new File([blob], fileName, {
            type: blob.type,
            lastModified: Date.now()
          });
          
          console.log(`[压缩] 完成！最终大小: ${(compressedFile.size / 1024 / 1024).toFixed(2)}MB`);
          resolve(compressedFile);
        } else {
          // 继续降低质量
          compressToSize(canvas, fileName, maxSizeBytes, quality - 0.1)
            .then(resolve)
            .catch(reject);
        }
      },
      'image/jpeg',
      quality
    );
  });
}

/**
 * 批量压缩图片
 * @param {File[]} files - 文件数组
 * @param {Object} options - 压缩选项
 * @returns {Promise<File[]>} 压缩后的文件数组
 */
export async function compressImages(files, options = {}) {
  const results = [];
  
  for (const file of files) {
    try {
      const compressed = await compressImage(file, options);
      results.push(compressed);
    } catch (error) {
      console.error(`压缩失败: ${file.name}`, error);
      // 压缩失败则使用原文件
      results.push(file);
    }
  }
  
  return results;
}

export default {
  compressImage,
  compressImages
};

