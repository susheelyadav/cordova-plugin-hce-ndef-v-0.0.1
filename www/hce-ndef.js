var exec = require('cordova/exec');

module.exports = {
  setNdefUrl: function (url, success, error) {
    exec(success || function(){}, error || function(){}, 'HceNdefPlugin', 'setNdefUrl', [url || ""]);
  },
  setNdefText: function (text, success, error) {
    exec(success || function(){}, error || function(){}, 'HceNdefPlugin', 'setNdefText', [text || ""]);
  },
  clearNdef: function(success, error) {
    exec(success || function(){}, error || function(){}, 'HceNdefPlugin', 'clearNdef', []);
  }
};