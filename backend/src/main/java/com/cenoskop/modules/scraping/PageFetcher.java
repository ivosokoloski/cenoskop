package com.cenoskop.modules.scraping;

/** Gives the HTML of a web page. Tests use a fake one, so they never touch the real site. */
interface PageFetcher {

    String fetch(String url);
}
