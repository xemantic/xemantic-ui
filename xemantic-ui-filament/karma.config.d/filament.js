// the WebAssembly of Filament, and the script loading it: served only, as the view adds the script itself
config.files.push({
    pattern: 'kotlin/xemantic-ui-filament/*',
    watched: false,
    included: false,
    served: true
});

// WebGL 2 drawn by the processor: the machines the workflows run on have no graphics card
config.browsers = ['ChromeHeadlessWebGL'];
config.customLaunchers = Object.assign({}, config.customLaunchers, {
    ChromeHeadlessWebGL: {
        base: 'ChromeHeadless',
        flags: [
            '--use-angle=swiftshader',
            '--enable-unsafe-swiftshader',
            '--ignore-gpu-blocklist'
        ]
    }
});

// loading Filament, and compiling its shaders, takes the processor longer than the 2 seconds Mocha gives a test
config.client = config.client || {};
config.client.mocha = Object.assign({}, config.client.mocha, { timeout: 60000 });
