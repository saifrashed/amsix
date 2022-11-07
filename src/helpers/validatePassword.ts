export const validatePassword = (value: string) => {
  let error;
  // TODO decide on password validation regex
  if (!/^(?=.*\d).{4,12}$/i.test(value)) {
    error = "Invalid password";
  }
  return error;
};
