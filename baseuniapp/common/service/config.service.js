let BASE_URL = ''
let BASE_URL_STATIC = ''

if (process.env.NODE_ENV == 'development') {
    BASE_URL = 'http://localhost:9999' // 开发环境
} else  {
	BASE_URL = 'http://localhost:9999' // 生产环境
}
if (process.env.NODE_ENV == 'development') {
    BASE_URL_STATIC = 'http://localhost:9999' // 开发环境
} else  {
	BASE_URL_STATIC = 'http://localhost:9999' // 生产环境
}
let staticDomainURL = BASE_URL_STATIC+ '/sys/common/static';

const configService = {
	apiUrl: BASE_URL,
	staticDomainURL: staticDomainURL
};

export default configService
