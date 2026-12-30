/**
 * Generates a unique fake user object for every test run.
 */
function createUniqueUser(prefix = 'qauser') {
  const uniqueSuffix = `${Date.now()}${Math.floor(Math.random() * 10000)}`;
  const username = `${prefix}_${uniqueSuffix}`.slice(0, 20);
  return {
    firstName: 'Ada',
    lastName: 'Tester',
    address: '12 Fake Street',
    city: 'Lagos',
    state: 'LA',
    zipCode: '100001',
    phone: '08000000000',
    ssn: '123-45-6789',
    username,
    password: `P@ss${uniqueSuffix.slice(-6)}!`,
  };
}

function parseCurrency(text) {
  const cleaned = text.replace(/[^0-9.-]/g, '');
  const value = Number.parseFloat(cleaned);
  if (Number.isNaN(value)) {
    throw new Error(`Unable to parse currency from text: "${text}"`);
  }
  return value;
}

module.exports = {
  createUniqueUser,
  parseCurrency,
};
