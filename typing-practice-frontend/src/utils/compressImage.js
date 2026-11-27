/**
 * 压缩图片
 * @param {File} file 原始文件
 * @param {Object} options
 * @param {number} options.maxSize 最长边像素，默认 512
 * @param {number} options.quality JPEG 质量 0~1，默认 0.8
 * @returns {Promise<File>} 压缩后的 File
 */
export function compressImage(file, { maxSize = 512, quality = 0.8 } = {}) {
    return new Promise((resolve, reject) => {
        if (!file.type.startsWith('image/')) {
            reject(new Error('不是图片文件'))
            return
        }

        if (file.type === 'image/gif') {
            resolve(file)
            return
        }

        const img = new Image()
        const url = URL.createObjectURL(file)

        img.onload = () => {
            URL.revokeObjectURL(url)

            let { width, height } = img
            if (width > maxSize || height > maxSize) {
                if (width > height) {
                    height = Math.round((height * maxSize) / width)
                    width = maxSize
                } else {
                    width = Math.round((width * maxSize) / height)
                    height = maxSize
                }
            }

            const canvas = document.createElement('canvas')
            canvas.width = width
            canvas.height = height

            const ctx = canvas.getContext('2d')
            ctx.fillStyle = '#fff'
            ctx.fillRect(0, 0, width, height)
            ctx.drawImage(img, 0, 0, width, height)

            canvas.toBlob(
                blob => {
                    if (!blob) {
                        reject(new Error('压缩失败'))
                        return
                    }
                    if (blob.size >= file.size) {
                        resolve(file)
                        return
                    }
                    const outName = file.name.replace(/\.[^.]+$/, '') + '.jpg'
                    resolve(new File([blob], outName, { type: 'image/jpeg' }))
                },
                'image/jpeg',
                quality
            )
        }

        img.onerror = () => {
            URL.revokeObjectURL(url)
            reject(new Error('图片加载失败'))
        }

        img.src = url
    })
}