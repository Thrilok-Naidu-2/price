/*globals describe:true, it:true, expect:true, before:true, beforeEach:true, after:true, afterEach:true*/
/*jslint node: true */

var grunt = require('grunt');
var async = require('async');
var chai = require('chai');
var assert = require('chai').assert;
var expect = require('chai').expect;
var request = require('request');
var chaiHttp = require('chai-http');
var fs = require('fs');
var async = require('async');
var isProdEnv = false;
var baseurl =  grunt.template.process("<%= 'https://api-' +   grunt.option('env') +  '.marksandspencer.com/v1/product/mock/listing' %>");

chai.use(chaiHttp);
if (grunt.option('env') == 'prod') {
	isProdEnv = true;
}

console.log('grunt option env is', grunt.option('env'));
authentication = function(){
	var env = grunt.option('env');
	var apikey = 'MSAuth apikey=u2iBlfq1K87gOPdjoqFKASYcWegRIcym, secretkey=GMjDDOsBbc3FebSO';
	return apikey
}

var authHeader = authentication();

console.log('auth header is', authHeader);

describe('Product API ',function() {
  before(function () {
      this.timeout(100000);
  });
  beforeEach(function () {
    //console.log('initialize each test');
  });

    validListingRequest = function (){
        var getValidateCardRequest  = {
            "url": baseurl,
            "responseCode": 200,
            "responseAssert": "200 OK"
        };

        return getValidateCardRequest;
    }

        
	describe('Product Test for Json Response : GET /product/listing', function() {
	    	
		this.timeout(10000);
	    	
	    	var getRequest = validListingRequest();
	    	
	    	it('Should return ' + getRequest.responseAssert + ' and return some services', function(done) {
	    		console.log("\n************************** test 1 smoke test to check that api works the following deployment **********************");
	    		
	    	    var options = {
	                       url: getRequest.url,
	                       headers: {
	                           'User-Agent': 'request',
	                           'Content-Type':'application/json',
	                           'Authorization':authHeader
	                       }
	                }
                console.log("request url is : \n", getRequest.url);
                request.get(options, function (error, response, body) {
                   console.log("response body is : \n", body);
                   var jsonResponseBody = JSON.parse(body);
                   console.log(jsonResponseBody["product"]);
                   console.log(jsonResponseBody.product.listing[1].name);
                   assert.equal(getRequest.responseCode, response.statusCode );
                   assert.property(jsonResponseBody, 'product');
                   assert.equal(jsonResponseBody.product.listing[0].name, 'test-service1');
                   assert.equal(jsonResponseBody.product.listing[1].name, 'test-service2');
                   assert.equal(jsonResponseBody.product.listing[2].name, 'test-service3');
                   done();
	               console.log("\n************************** test 1 end **********************");
    	        })   	
            }) 
	    });
});
