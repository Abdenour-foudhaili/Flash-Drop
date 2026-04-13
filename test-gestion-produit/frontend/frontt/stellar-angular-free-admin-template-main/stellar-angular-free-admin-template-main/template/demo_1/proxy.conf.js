const PROXY_CONFIG = {
  "/products": {
    target: "http://127.0.0.1:8081",
    secure: false,
    changeOrigin: true,
    logLevel: "debug"
  },
  "/api": {
    target: "http://127.0.0.1:8081",
    secure: false,
    changeOrigin: true,
    logLevel: "debug"
  }
};

module.exports = PROXY_CONFIG;
