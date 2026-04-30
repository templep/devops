const { Builder, Browser, By, Key, until } = require('selenium-webdriver');

(async function testCreatePoll() {
   
        let driver = await new Builder().forBrowser('chrome').build();
    try {
        await driver.get('http://localhost:4200/create');

        await driver.findElement(By.id('titre')).sendKeys('Reunion 1', Key.RETURN);
        await driver.findElement(By.id('lieu')).sendKeys('Rennes', Key.RETURN);
        await driver.findElement(By.id('desc')).sendKeys('une premiere description de test', Key.RETURN);

        await driver.findElement(By.id('repas')).click();
        await driver.findElement(By.className('float-right')).click();

    } catch (error) {
        console.error(error);
    } finally {
        await driver.quit();
    }
})();