import { expect } from '@playwright/test';

class LoginPage {
  constructor(page) {
    this.page = page;

    // Login form elements
    this.usernameInput = '#user-name';
    this.passwordInput = '#password';
    this.loginButton = '#login-button';
    this.errorMessage = '[data-test="error"]';

    // Page elements
    this.appLogo = '.login_logo';
  }

  async open() {
    await this.page.goto('https://www.saucedemo.com/');
    await this.page.waitForLoadState('networkidle');
    await this.page.waitForTimeout(2000); // انتظار 2 ثانية لترى الصفحة
  }

  async login(username, password) {
    await this.page.fill(this.usernameInput, username);
    await this.page.waitForTimeout(1000); // انتظار ثانية بعد ملء اليوزر

    await this.page.fill(this.passwordInput, password);
    await this.page.waitForTimeout(1000); // انتظار ثانية بعد ملء الباسورد

    await this.page.click(this.loginButton);
    await this.page.waitForTimeout(2000); // انتظار 2 ثانية لترى النتيجة
  }

  async getErrorMessage() {
    return await this.page.textContent(this.errorMessage);
  }

  async isAppLogoVisible() {
    return await this.page.isVisible(this.appLogo);
  }
}

export default LoginPage;
