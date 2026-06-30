(function () {
    var sourceSelect = document.getElementById('sourceAccountSelect');
    var beneficiarySelect = document.getElementById('beneficiarySelect');

    if (!sourceSelect || !beneficiarySelect) {
        return;
    }

    function filterBeneficiaries() {
        var selectedOwner = sourceSelect.value;
        Array.prototype.forEach.call(beneficiarySelect.options, function (option, index) {
            if (index === 0) {
                option.hidden = false;
                return;
            }

            var optionOwner = option.getAttribute('data-owner');
            var matches = selectedOwner && optionOwner === selectedOwner;
            option.hidden = !matches;
            if (!matches && option.selected) {
                beneficiarySelect.value = '';
            }
        });
    }

    sourceSelect.addEventListener('change', filterBeneficiaries);
    filterBeneficiaries();
})();
