const UglifyJsPlugin = require('uglifyjs-webpack-plugin');
const HtmlWebpackPlugin = require('html-webpack-plugin');
// const ExtractTextPlugin = require('extract-text-webpack-plugin');
var CleanWebpackPlugin = require('clean-webpack-plugin');
const webpack = require('webpack');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');
const devMode = process.env.NODE_ENV === 'development'; console.log('devMode', devMode);

let HtmlWebpackPluginOption = {
    index: new HtmlWebpackPlugin({
        filename: 'index.html',
        template: './app/html/index.html',
        hash: true,
        chunks: ['vendor', 'index'],
        minify: {
            removeComments: true,
            collapseWhitespace: true,
            removeScriptTypeAttributes: true,
            removeStyleLinkTypeAttributes: true
        },
        chunksSortMode: 'none'
    }),
};

let entryOption = {
    index: ['./app/js/index.js'],
}

//选择入口
let entryString = 'index';


//__dirname是node.js中的一个全局变量，它指向当前执行脚本所在的目录
const config = {
    mode: 'none',
    // devtool: 'eval-source-map',
    devtool: false,
    entry: {
        vendor: ['react', 'react-dom', 'react-router']
    }, //入口文件
    output: { //输出目录
        path: __dirname + "/dist", //打包后的js文件存放的地方
        filename: devMode ? "js/[name].js" : "js/[name].[chunkhash].js", //打包后的js文件名
        publicPath: (!devMode && entryString !== 'index') ? "./" : "/" //打包发布版本(除index外)时这里要改成 ./
    },
    devServer: {
        openPage: '',
        open: true,
        inline: true,
        hot: true,
        compress: true,
        overlay: true,
        port: 3000,
        historyApiFallback: true,
    },
    module: {
        rules: [{
            test: /\.(jsx|js)$/,
            use: [{
                loader: 'babel-loader?presets[]=react,presets[]=es2015,presets[]=stage-0',
                query: {
                    presets: ['react', 'es2015', 'stage-0'],
                    plugins: [
                        ['import', {
                            "libraryName": "antd",
                            "style": "css"
                        }],
                        ["import", {
                            libraryName: "antd-mobile",
                            style: "css"
                        }]
                    ]
                }
            }, {
                loader: 'eslint-loader'
            }],
            exclude: '/node_modules/'
        }, {
            test: /\.css$/,
            // loader: 'style-loader!css-loader',
            use: [
                {
                    loader: MiniCssExtractPlugin.loader,
                    options: {
                        // you can specify a publicPath here
                        // by default it uses publicPath in webpackOptions.output
                        publicPath: '../',
                        hmr: process.env.NODE_ENV === 'development',
                    },
                },
                'css-loader',
            ],
            exclude: '/node_modules/',
        }, {
            test: /\.(png|gif|jpg|jpeg|bmp)$/,
            use: {
                loader: 'url-loader?limit=8192&name=img/[name].[ext]'
            }
        }]
    },
    optimization: {
        minimizer: [new UglifyJsPlugin({
            parallel: 4,
            uglifyOptions: {
                warnings: false,
                compress: {
                    drop_debugger: true, //打包正式版需要改成true
                    drop_console: true //打包正式版需要改成true
                },
                output: {
                    comments: false,
                }
            }
        })],
        // runtimeChunk: {
        //     name: "runtime"
        // },
        splitChunks: {
            cacheGroups: {
                vendor: {
                    test: /[\\/]node_modules[\\/]/,
                    name: "vendor",
                    priority: -20,
                    chunks: "all"
                }
            }
        },
    },
    plugins: [
        new CleanWebpackPlugin(['dist'], {
            root: '', // An absolute path for the root  of webpack.config.js
            verbose: true, // Write logs to console.
            dry: false // Do not delete anything, good for testing.
        }),

        devMode ? new MiniCssExtractPlugin({
            // 类似 webpackOptions.output里面的配置 可以忽略
            filename: 'css/[name].css',
            chunkFilename: 'css/[id].css',
        }) : new MiniCssExtractPlugin({
            // 类似 webpackOptions.output里面的配置 可以忽略
            filename: 'css/[name].[chunkhash].css',
            chunkFilename: 'css/[id].[chunkhash].css',
        }),

        HtmlWebpackPluginOption[entryString],

        new webpack.DefinePlugin({
            'process.env.NODE_ENV': '"production"'
        }),
        // new webpack.optimize.CommonsChunkPlugin({
        //     name: 'vendor',
        //     filename: 'js/vendor.js'
        // }),
    ]
};

module.exports = function (env, argv) {
    console.log('argv.mode', argv.mode);

    config.entry[entryString] = entryOption[entryString];

    if (argv.mode === "production") {
        //do something

    } else if (argv.mode === 'development') {
        //do something
        config.plugins.push(new webpack.HotModuleReplacementPlugin());
    }

    return config;
}

