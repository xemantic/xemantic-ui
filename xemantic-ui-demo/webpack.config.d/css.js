// minifies the style sheet bundled by the cssSupport of build.gradle.kts, next to the script, which stays minified by "..."
if (config.mode === "production") {
    const CssMinimizerPlugin = require("css-minimizer-webpack-plugin");
    config.optimization = config.optimization || {};
    config.optimization.minimizer = ["...", new CssMinimizerPlugin()];
}
