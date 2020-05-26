const webpack = require('webpack');
const path = require('path');
const UglifyJsPlugin = require('uglifyjs-webpack-plugin');
const HtmlWebpackPlugin = require('html-webpack-plugin');
// const ExtractTextPlugin = require('extract-text-webpack-plugin');
const CleanWebpackPlugin = require('clean-webpack-plugin');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');
// const CopyWebpackPlugin = require("copy-webpack-plugin");

const devMode = process.env.NODE_ENV === 'development'; console.log('devMode', devMode);

let HtmlWebpackPluginOption = {
    index: new HtmlWebpackPlugin({
        filename: 'index.html',
        template: './app/html/index.html',
        hash: true,
        chunks: ['vendor', 'index', 'antd', 'amap'],
        minify: {
            removeComments: true,
            collapseWhitespace: true,
            removeScriptTypeAttributes: true,
            removeStyleLinkTypeAttributes: true
        },
        chunksSortMode: 'none',
        favicon: path.resolve('./app/img/fwwbIcon.ico')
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
        vendor: ['react', 'react-dom', 'react-router'],
    }, //入口文件
    output: { //输出目录
        path: __dirname + "/dist", //打包后的js文件存放的地方
        filename: devMode ? "js/[name].js" : "js/[name].[chunkhash].js", //打包后的js文件名
        publicPath: "/" //打包发布版本(除index外)时这里要改成 ./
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
                options: {
                    presets: ['react', 'es2015', 'stage-0'],
                    plugins: [
                        ['import', {
                            "libraryName": "antd",
                            "style": "css"
                        }],
                    ]
                }
            }, {
                loader: 'eslint-loader'
            }],
            exclude: '/node_modules/'
        }, {
            test: /\.css$/,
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
        splitChunks: {
            cacheGroups: {
                vendor: {
                    test: /[\\/]node_modules[\\/]/,
                    name: "vendor",
                    priority: -20,
                    chunks: 'all',
                },
                antd: {
                    test: /[\\/]node_modules[\\/]antd/,
                    name: "antd",
                    priority: 1,
                    chunks: 'all',
                },
                amap: {
                    test: /[\\/]node_modules[\\/]react-amap/,
                    name: "amap",
                    priority: 100,
                    chunks: 'all',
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

        new webpack.IgnorePlugin(/^\.\/locale$/, /moment$/),
    ],
    // externals: {
    //     'react': 'React',
    //     'react-dom': 'ReactDOM',
    //     'react-router': 'ReactRouter',
    //     'react-amap': 'ReactAMAP',
    //     'Axios': 'axios',
    // },
};

// const BundleAnalyzerPlugin = require("webpack-bundle-analyzer").BundleAnalyzerPlugin;
// config.plugins.push(new BundleAnalyzerPlugin());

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

