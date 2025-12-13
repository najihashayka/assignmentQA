import { test, expect } from '@playwright/test';
import LoginPage from '../pages/LoginPage';

test.describe('Login Page - SauceDemo', () => {

  test('Valid login', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('standard_user', 'secret_sauce');

    await expect(page).toHaveURL(/inventory.html/);
  });

  test('Invalid password', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('standard_user', 'wrong_pass');

    expect(await loginPage.getErrorMessage())
      .toContain('Username and password do not match');
  });

  test('Empty username', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('', 'secret_sauce');

    expect(await loginPage.getErrorMessage())
      .toContain('Username is required');
  });

  test('Empty password', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('standard_user', '');

    expect(await loginPage.getErrorMessage())
      .toContain('Password is required');
  });

  test('Locked out user', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('locked_out_user', 'secret_sauce');

    expect(await loginPage.getErrorMessage())
      .toContain('locked out');
  });

  test('Invalid username', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('invalid_user', 'secret_sauce');

    expect(await loginPage.getErrorMessage())
      .toContain('Username and password do not match');
  });

  test('Both username and password empty', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();
    await loginPage.login('', '');

    expect(await loginPage.getErrorMessage())
      .toContain('Username is required');
  });

  test('UI Elements Visibility', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.open();

    // Check if all required elements are visible
    await expect(page.locator(loginPage.usernameInput)).toBeVisible();
    await expect(page.locator(loginPage.passwordInput)).toBeVisible();
    await expect(page.locator(loginPage.loginButton)).toBeVisible();
    expect(await loginPage.isAppLogoVisible()).toBe(true);
  });

});
