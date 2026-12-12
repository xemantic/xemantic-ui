// The router gives each page of the demo a location of its own, like /navigation,
// which can be loaded directly: the development server serves index.html at any of them.
if (config.devServer) {
    config.devServer.historyApiFallback = true
}
